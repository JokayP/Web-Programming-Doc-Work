
import {
  getAudioExtension,
  selectSupportedMimeType,
} from "./audioFormat";

import { releaseMicrophone } from "./microphone";

export interface AudioRecording {
  blob: Blob;
  mimeType: string;
  durationMs: number;
  sizeBytes: number;
  fileName: string;
}

export type AudioRecorderErrorCode =
  | "UNSUPPORTED"
  | "INVALID_STATE"
  | "START_FAILED"
  | "STOP_FAILED"
  | "RECORDING_FAILED"
  | "EMPTY_RECORDING"
  | "UNSUPPORTED_FORMAT"
  | "CANCELLED";

export class AudioRecorderError extends Error {
  readonly code: AudioRecorderErrorCode;

  constructor(code: AudioRecorderErrorCode, message: string) {
    super(message);
    this.name = "AudioRecorderError";
    this.code = code;
  }
}

export interface AudioRecorderOptions {
  onError?: (error: AudioRecorderError) => void;
  onStop?: (recording: AudioRecording) => void;
}

export class AudioRecorder {
  private readonly stream: MediaStream;
  private readonly recorder: MediaRecorder;
  private readonly options: AudioRecorderOptions;

  private chunks: Blob[] = [];
  private startedAt: number | null = null;
  private stoppedAt: number | null = null;

  private started = false;
  private disposed = false;
  private settled = false;

  private resolveStop?: (recording: AudioRecording) => void;
  private rejectStop?: (error: AudioRecorderError) => void;

  constructor(
    stream: MediaStream,
    options: AudioRecorderOptions = {},
  ) {
    this.stream = stream;
    this.options = options;

    if (typeof MediaRecorder === "undefined") {
      releaseMicrophone(stream);

      throw new AudioRecorderError(
        "UNSUPPORTED",
        "MediaRecorder is not available.",
      );
    }

    const mimeType = selectSupportedMimeType();

    try {
      this.recorder = mimeType
        ? new MediaRecorder(stream, { mimeType })
        : new MediaRecorder(stream);
    } catch {
      releaseMicrophone(stream);

      throw new AudioRecorderError(
        "START_FAILED",
        "Could not initialize the audio recorder.",
      );
    }

    this.recorder.addEventListener(
      "dataavailable",
      this.handleDataAvailable,
    );

    this.recorder.addEventListener(
      "stop",
      this.handleStop,
    );

    this.recorder.addEventListener(
      "error",
      this.handleError,
    );
  }

  get state(): RecordingState {
    return this.recorder.state;
  }

  start(): void {
    if (
      this.disposed ||
      this.settled ||
      this.started ||
      this.recorder.state !== "inactive"
    ) {
      throw new AudioRecorderError(
        "INVALID_STATE",
        "The recorder cannot be started.",
      );
    }

    this.chunks = [];
    this.startedAt = performance.now();
    this.stoppedAt = null;
    this.started = true;

    try {
      this.recorder.start(1000);
    } catch {
      this.dispose();

      throw new AudioRecorderError(
        "START_FAILED",
        "Could not start audio recording.",
      );
    }
  }

  stop(): Promise<AudioRecording> {
    if (
      this.disposed ||
      this.settled ||
      this.resolveStop ||
      this.recorder.state === "inactive"
    ) {
      return Promise.reject(
        new AudioRecorderError(
          "INVALID_STATE",
          "No active recording can be stopped.",
        ),
      );
    }

    this.stoppedAt = performance.now();

    return new Promise<AudioRecording>((resolve, reject) => {
      this.resolveStop = resolve;
      this.rejectStop = reject;

      try {
        this.recorder.stop();
      } catch {
        this.fail(
          new AudioRecorderError(
            "STOP_FAILED",
            "Could not stop audio recording.",
          ),
        );
      }
    });
  }

  private handleDataAvailable = (event: BlobEvent): void => {
    if (
      !this.disposed &&
      !this.settled &&
      event.data.size > 0
    ) {
      this.chunks.push(event.data);
    }
  };

  private handleStop = (): void => {
    if (this.disposed || this.settled) {
      return;
    }

    const mimeType =
      this.recorder.mimeType ||
      this.chunks.find((chunk) => chunk.type)?.type ||
      "";

    const blob = new Blob(this.chunks, {
      type: mimeType,
    });

    if (blob.size === 0) {
      this.fail(
        new AudioRecorderError(
          "EMPTY_RECORDING",
          "The recording does not contain audio data.",
        ),
      );

      return;
    }

    let extension: string;

    try {
      extension = getAudioExtension(blob.type);
    } catch {
      this.fail(
        new AudioRecorderError(
          "UNSUPPORTED_FORMAT",
          "The recorded audio format is unsupported.",
        ),
      );

      return;
    }

    const endTime = this.stoppedAt ?? performance.now();
    const startTime = this.startedAt ?? endTime;

    const durationMs = Math.max(
      0,
      Math.round(endTime - startTime),
    );

    const recording: AudioRecording = {
      blob,
      mimeType: blob.type,
      durationMs,
      sizeBytes: blob.size,
      fileName: `recording.${extension}`,
    };

    const resolve = this.resolveStop;

    this.settled = true;
    this.cleanup();

    resolve?.(recording);
    this.options.onStop?.(recording);
  };

  private handleError = (): void => {
    this.fail(
      new AudioRecorderError(
        "RECORDING_FAILED",
        "An error occurred during audio recording.",
      ),
    );
  };

  private fail(error: AudioRecorderError): void {
    if (this.disposed || this.settled) {
      return;
    }

    this.settled = true;

    const reject = this.rejectStop;

    this.cleanup();

    if (this.recorder.state !== "inactive") {
      try {
        this.recorder.stop();
      } catch {
        // The microphone tracks have already been released.
      }
    }

    reject?.(error);
    this.options.onError?.(error);
  }

  private cleanup(): void {
    this.recorder.removeEventListener(
      "dataavailable",
      this.handleDataAvailable,
    );

    this.recorder.removeEventListener(
      "stop",
      this.handleStop,
    );

    this.recorder.removeEventListener(
      "error",
      this.handleError,
    );

    releaseMicrophone(this.stream);

    this.chunks = [];
    this.resolveStop = undefined;
    this.rejectStop = undefined;
  }

  dispose(): void {
    if (this.disposed || this.settled) {
      return;
    }

    this.disposed = true;

    const reject = this.rejectStop;

    this.cleanup();

    if (this.recorder.state !== "inactive") {
      try {
        this.recorder.stop();
      } catch {
        // The microphone tracks have already been released.
      }
    }

    reject?.(
      new AudioRecorderError(
        "CANCELLED",
        "The recording was cancelled.",
      ),
    );
  }
}
