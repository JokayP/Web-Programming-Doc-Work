import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import type { z } from "zod";
import { ApiClientError, apiFetch } from "../../shared/api/http";
import { preferencesSchema } from "./schemas";

type Preferences = z.infer<typeof preferencesSchema>;
interface Profile {
  id: string;
  email: string;
  displayName: string;
  roles: string[];
  entitlement: string;
  preferences: Preferences;
}

export function ProfilePage() {
  const profile = useQuery({
    queryKey: ["me"],
    meta: { inlineError: true },
    queryFn: ({ signal }) => apiFetch<Profile>("/me", { auth: true, signal }),
  });

  return <section className="py-8">
    <h1>Perfil</h1>
    {profile.isPending ? <p role="status">Cargando perfil…</p> : profile.data ?
      <PreferencesForm profile={profile.data} /> :
      <p role="alert">No pudimos cargar tu perfil. <button onClick={() => void profile.refetch()}>Reintentar</button></p>}
  </section>;
}

function PreferencesForm({ profile }: { profile: Profile }) {
  const queries = useQueryClient();
  const { register, handleSubmit, setError, reset, formState: { errors } } = useForm<Preferences>({
    resolver: zodResolver(preferencesSchema),
    defaultValues: profile.preferences,
  });
  const save = useMutation({
    meta: { inlineError: true },
    mutationFn: (body: Preferences) => apiFetch<Profile>("/me/preferences", { auth: true, method: "PUT", body }),
    onSuccess: (updated) => {
      queries.setQueryData(["me"], updated);
      reset(updated.preferences);
    },
    onError: (error) => {
      if (error instanceof ApiClientError && error.fieldErrors.length) {
        for (const { field } of error.fieldErrors) {
          if (Object.hasOwn(preferencesSchema.shape, field)) {
            setError(field as keyof Preferences, { message: "Revisa este valor." }, { shouldFocus: true });
          }
        }
      }
    },
  });

  return <>
    <p>{profile.displayName} · {profile.email}</p>
    <p>Plan: {profile.entitlement}</p>
    <form noValidate onSubmit={handleSubmit((values) => { if (!save.isPending) save.mutate(values); })}>
      <label htmlFor="preferredLanguage">Idioma preferido</label>
      <select id="preferredLanguage" {...register("preferredLanguage")} aria-invalid={Boolean(errors.preferredLanguage)}
        aria-describedby={errors.preferredLanguage ? "language-error" : undefined}>
        <option value="ES">Español</option><option value="EN">Inglés</option>
      </select>
      {errors.preferredLanguage && <p id="language-error" role="alert">{errors.preferredLanguage.message}</p>}
      <label htmlFor="audioRetentionDays">Retención de audio (días)</label>
      <input id="audioRetentionDays" type="number" min={1} max={30}
        aria-invalid={Boolean(errors.audioRetentionDays)} aria-describedby={errors.audioRetentionDays ? "retention-error" : undefined}
        {...register("audioRetentionDays", { valueAsNumber: true })} />
      {errors.audioRetentionDays && <p id="retention-error" role="alert">{errors.audioRetentionDays.message}</p>}
      <label><input type="checkbox" {...register("weeklyReportOptIn")} /> Recibir informe semanal</label>
      {errors.weeklyReportOptIn && <p role="alert">{errors.weeklyReportOptIn.message}</p>}
      <button disabled={save.isPending}>Guardar preferencias</button>
      {save.isError && !Object.keys(errors).length && <p role="alert">No pudimos guardar tus preferencias.</p>}
      {save.isSuccess && <p role="status">Preferencias guardadas.</p>}
    </form>
  </>;
}
