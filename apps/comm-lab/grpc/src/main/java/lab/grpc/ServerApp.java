package lab.grpc;

import io.grpc.ServerBuilder;

public class ServerApp {
    public static void main(String[] args) throws Exception {
        ServerBuilder.forPort(9090).build().start().awaitTermination();
    }
}
