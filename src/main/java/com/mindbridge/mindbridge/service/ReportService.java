package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final ChildRepository childRepository;
    private final NotificationService notificationService;

    // Générer rapport
    @Transactional
    public Report generateReport(UUID childId, ReportTypeEnum type) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));

        LocalDate fin = LocalDate.now();
        LocalDate debut = type == ReportTypeEnum.HEBDOMADAIRE ?
                fin.minusWeeks(1) : fin.minusMonths(1);

        Report report = Report.builder()
                .child(child)
                .type(type)
                .periodeDebut(debut)
                .periodeFin(fin)
                .pdfUrl("/reports/" + childId + "_" +
                        type.name().toLowerCase() + "_" + fin + ".pdf")
                .build();

        Report saved = reportRepository.save(report);

        // Notifier le parent
        notificationService.send(
                child.getParent().getId(),
                "Rapport " + type.name().toLowerCase() +
                " disponible pour " + child.getNom(),
                NotifTypeEnum.RAPPORT_PRET
        );

        return saved;
    }

    // Voir rapports d'un enfant
    public List<Report> getReportsByChild(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        return reportRepository.findByChildOrderByCreatedAtDesc(child);
    }
}
