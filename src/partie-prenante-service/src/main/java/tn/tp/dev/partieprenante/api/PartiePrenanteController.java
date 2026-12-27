package tn.tp.dev.partieprenante.api;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.tp.dev.partieprenante.application.LivrableContext;
import tn.tp.dev.partieprenante.application.FichePartiePrenante;
import tn.tp.dev.partieprenante.application.PartiePrenanteService;
import tn.tp.dev.partieprenante.application.TableauDeBord;
import tn.tp.dev.partieprenante.domain.Feedback;
import tn.tp.dev.partieprenante.domain.vo.StrategieGestion;

@RestController
@RequestMapping("/parties-prenantes")
public class PartiePrenanteController {

    private final PartiePrenanteService service;

    public PartiePrenanteController(PartiePrenanteService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FichePartiePrenante identifier(@Valid @RequestBody Requests.Identifier request) {
        return service.identifier(request.projetId(), request.nom(), request.type(), request.role(),
                request.email(), request.utilisateurId());
    }

    @GetMapping
    public List<FichePartiePrenante> consulterRegistre(@RequestParam String projetId,
                                                       @RequestParam(required = false) StrategieGestion strategie) {
        return service.consulterRegistre(projetId, strategie);
    }

    @GetMapping("/{id}")
    public FichePartiePrenante consulter(@PathVariable String id) {
        return service.consulter(id);
    }

    @PutMapping("/{id}/evaluation")
    public FichePartiePrenante evaluer(@PathVariable String id, @RequestBody Requests.Evaluer request) {
        return service.evaluer(id, request.pouvoir(), request.interet());
    }

    @PutMapping("/{id}/plan-engagement")
    public FichePartiePrenante planifier(@PathVariable String id, @Valid @RequestBody Requests.Planifier request) {
        return service.planifierEngagement(id, request.toPlan());
    }

    @PutMapping("/{id}/engagement")
    public FichePartiePrenante mettreAJourEngagement(@PathVariable String id, @Valid @RequestBody Requests.Engagement request) {
        return service.mettreAJourEngagement(id, request.niveau());
    }

    @PostMapping("/{id}/feedbacks")
    @ResponseStatus(HttpStatus.CREATED)
    public Feedback donnerFeedback(@PathVariable String id, @Valid @RequestBody Requests.Feedback request) {
        return service.donnerFeedback(id, request.texte());
    }

    @GetMapping("/{id}/feedbacks")
    public List<Feedback> consulterFeedbacks(@PathVariable String id) {
        return service.consulterFeedbacks(id);
    }

    @GetMapping("/{id}/tableau-de-bord")
    public TableauDeBord consulterTableauDeBord(@PathVariable String id) {
        return service.consulterTableauDeBord(id);
    }

    @PutMapping("/{id}/livrables/{livrableId}/validation")
    public LivrableContext.Livrable validerLivrable(@PathVariable String id, @PathVariable String livrableId) {
        return service.validerLivrable(id, livrableId);
    }
}
