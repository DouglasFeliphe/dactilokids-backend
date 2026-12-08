package com.dactilokids.api.dashboard;

import com.dactilokids.api.dashboard.DashboardResponse.Medal;
import com.dactilokids.api.dashboard.DashboardResponse.WeekBar;
import com.dactilokids.api.entity.Assessment;
import com.dactilokids.api.repository.AssessmentRepository;
import com.dactilokids.api.repository.SessionRepository;
import com.dactilokids.api.repository.StudentRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

  private static final String GOLD_GRADE = "10.0";
  private static final int WEEK_DAYS = 7;

  private final StudentRepository studentRepository;
  private final SessionRepository sessionRepository;
  private final AssessmentRepository assessmentRepository;

  public DashboardService(
      StudentRepository studentRepository,
      SessionRepository sessionRepository,
      AssessmentRepository assessmentRepository) {
    this.studentRepository = studentRepository;
    this.sessionRepository = sessionRepository;
    this.assessmentRepository = assessmentRepository;
  }

  public DashboardResponse get() {
    List<Assessment> last30 = assessmentRepository.findTop30ByOrderByDateDesc();

    int avgPpm =
        (int) Math.round(last30.stream().mapToInt(Assessment::getPpm).average().orElse(0));
    int avgAccuracy =
        (int) Math.round(last30.stream().mapToInt(Assessment::getAccuracy).average().orElse(0));

    long activeNow = sessionRepository.countByStatus("active");
    long students = studentRepository.count();

    List<Assessment> recent = assessmentRepository.findTop3ByOrderByDateDesc();
    List<WeekBar> weekBars = buildWeekBars();
    Medal latestMedal = buildLatestMedal();

    return new DashboardResponse(
        1L, activeNow, students, avgPpm, avgAccuracy, weekBars, recent, latestMedal);
  }

  private List<WeekBar> buildWeekBars() {
    Optional<Assessment> anchor = assessmentRepository.findFirstByOrderByDateDesc();
    if (anchor.isEmpty()) {
      return List.of();
    }

    LocalDate end = anchor.get().getDate().atZone(ZoneOffset.UTC).toLocalDate();
    LocalDate start = end.minusDays(WEEK_DAYS - 1);
    Instant from = start.atStartOfDay(ZoneOffset.UTC).toInstant();
    Instant to = end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

    Map<LocalDate, Long> counts =
        assessmentRepository.findByDateGreaterThanEqualAndDateLessThan(from, to).stream()
            .collect(
                Collectors.groupingBy(
                    assessment -> assessment.getDate().atZone(ZoneOffset.UTC).toLocalDate(),
                    Collectors.counting()));

    List<WeekBar> bars = new ArrayList<>(WEEK_DAYS);
    for (int i = 0; i < WEEK_DAYS; i++) {
      LocalDate day = start.plusDays(i);
      bars.add(
          new WeekBar(
              String.format("%02d/%02d", day.getDayOfMonth(), day.getMonthValue()),
              counts.getOrDefault(day, 0L)));
    }
    return bars;
  }

  private Medal buildLatestMedal() {
    return assessmentRepository
        .findFirstByGradeOrderByDateDesc(GOLD_GRADE)
        .map(
            assessment ->
                new Medal(
                    "🥇",
                    "Medalha de Ouro",
                    assessment.getStudentName() + " — Nota " + assessment.getGrade()))
        .orElse(null);
  }
}
