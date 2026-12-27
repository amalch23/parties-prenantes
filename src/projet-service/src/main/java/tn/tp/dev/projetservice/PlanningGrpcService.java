package tn.tp.dev.projetservice;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import tn.tp.dev.grpc.planning.*;

import java.util.List;
import java.util.Map;

@GrpcService
public class PlanningGrpcService extends PlanningServiceGrpc.PlanningServiceImplBase {

    private static final Map<String, AvancementResponse> AVANCEMENTS = Map.of(
            "P1", avancement(60, jalon("Cadrage", "2026-10-15", true), jalon("Prototype", "2026-12-10", true),
                    jalon("Version bêta", "2027-02-01", false), jalon("Livraison", "2027-03-30", false)),
            "P2", avancement(25, jalon("Cadrage", "2026-12-01", true), jalon("Maquettes", "2027-01-20", false)),
            "P3", avancement(100, jalon("Livraison", "2026-06-30", true)));

    private static AvancementResponse avancement(int pourcentage, Jalon... jalons) {
        return AvancementResponse.newBuilder().setPourcentage(pourcentage).addAllJalons(List.of(jalons)).build();
    }

    private static Jalon jalon(String nom, String date, boolean atteint) {
        return Jalon.newBuilder().setNom(nom).setDate(date).setAtteint(atteint).build();
    }

    @Override
    public void consulterAvancement(AvancementRequest request, StreamObserver<AvancementResponse> response) {
        response.onNext(AVANCEMENTS.getOrDefault(request.getProjetId(), AvancementResponse.getDefaultInstance()));
        response.onCompleted();
    }
}
