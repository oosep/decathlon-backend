package ee.joosep.decathlon.controller;

import ee.joosep.decathlon.entity.Sportlane;
import ee.joosep.decathlon.entity.Tulemus;
import ee.joosep.decathlon.repository.SportlaneRepository;
import ee.joosep.decathlon.repository.TulemusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/sportlased")
public class SportlaneController {

    @Autowired
    private SportlaneRepository sportlaneRepository;

    @Autowired
    private TulemusRepository tulemusRepository;

    @GetMapping
    public Page<Sportlane> getSportlased(
            @RequestParam(defaultValue = "0") int lehekylg,
            @RequestParam(defaultValue = "5") int suurus,
            @RequestParam(required = false) String riik,
            @RequestParam(defaultValue = "nimi") String sorteerimisveerg,
            @RequestParam(defaultValue = "asc") String suund
    ) {
        Pageable pageable = PageRequest.of(lehekylg, suurus);

        if (sorteerimisveerg.equals("punktid")) {
            if (suund.equals("desc")) {
                return sportlaneRepository.findAllSortedByPunktidDesc(riik, pageable);
            } else {
                return sportlaneRepository.findAllSortedByPunktidAsc(riik, pageable);
            }
        }

        Sort sort = suund.equals("desc")
                ? Sort.by(sorteerimisveerg).descending()
                : Sort.by(sorteerimisveerg).ascending();

        Pageable pageableWithSort = PageRequest.of(lehekylg, suurus, sort);

        if (riik != null && !riik.isEmpty()) {
            return sportlaneRepository.findByRiik(riik, pageableWithSort);
        }
        return sportlaneRepository.findAll(pageableWithSort);
    }

    @PostMapping
    public ResponseEntity<?> lisaSportlane(@RequestBody Sportlane sportlane) {
        if (sportlane.getNimi() == null || sportlane.getNimi().isEmpty()) {
            return ResponseEntity.badRequest().body("Viga: Sportlase nimi ei tohi olla tühi!");
        }
        if (sportlane.getRiik() == null || sportlane.getRiik().isEmpty()) {
            return ResponseEntity.badRequest().body("Viga: Sportlase riik ei tohi olla tühi!");
        }
        sportlaneRepository.save(sportlane);
        return ResponseEntity.ok(sportlaneRepository.findAll());
    }

    @PostMapping("/{id}/tulemus")
    public ResponseEntity<?> lisaTulemus(@PathVariable Long id, @RequestBody Tulemus tulemus) {
        Optional<Sportlane> sportlaneOpt = sportlaneRepository.findById(id);
        if (sportlaneOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Viga: Sportlast selle ID-ga ei leitud!");
        }
        if (tulemus.getSpordiala() == null || tulemus.getSpordiala().isEmpty()) {
            return ResponseEntity.badRequest().body("Viga: Spordiala ei tohi olla tühi!");
        }
        if (tulemus.getVaartus() < 0) {
            return ResponseEntity.badRequest().body("Viga: Tulemus ei tohi olla negatiivne!");
        }

        double punktid = tulemus.getVaartus() * 10;
        tulemus.setPunktid(punktid);
        tulemus.setSportlane(sportlaneOpt.get());
        tulemusRepository.save(tulemus);
        return ResponseEntity.ok(tulemusRepository.findBySportlaneId(id));
    }

    @GetMapping("/{id}/punktid")
    public ResponseEntity<?> getKogupunktid(@PathVariable Long id) {
        List<Tulemus> tulemused = tulemusRepository.findBySportlaneId(id);
        double kogupunktid = tulemused.stream()
                .mapToDouble(Tulemus::getPunktid)
                .sum();
        return ResponseEntity.ok("Kogupunktid: " + kogupunktid);
    }

    @DeleteMapping("/{id}")
    public void kustutaSportlane(@PathVariable Long id) {
        sportlaneRepository.deleteById(id);
    }
}