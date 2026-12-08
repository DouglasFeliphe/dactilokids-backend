package com.dactilokids.api.dashboard;

import com.dactilokids.api.entity.Assessment;
import java.util.List;

public record DashboardResponse(
    Long id,
    long activeNow,
    long students,
    int avgPpm,
    int avgAccuracy,
    List<WeekBar> weekBars,
    List<Assessment> recent,
    Medal latestMedal) {

  public record WeekBar(String label, long count) {}

  public record Medal(String emoji, String title, String subtitle) {}
}
