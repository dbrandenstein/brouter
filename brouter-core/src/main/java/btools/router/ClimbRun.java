/**
 * Pure helpers for the climb-run penalty (see StdPath.processWaySection).
 *
 * A climb run is a continuous stretch of way sections whose gradient is at or
 * above a threshold. Its cost is a piecewise linear, convex function of the run
 * length L:
 *
 *   excess(L) = penalty * max(0, min(L, hard) - limit) + hardPenalty * max(0, L - hard)
 *
 * (the hard tier is absent when hardLimit is 0). The penalty charged for a
 * section of length d that extends a run of length r is excess(r + d) - excess(r),
 * so over a whole run the sum telescopes to excess(total length). Only the part
 * of the run beyond the limit is priced.
 */
package btools.router;

final class ClimbRun {

  private ClimbRun() {
  }

  /**
   * @return true if a section of the given length and height difference
   * (positive = climbing in travel direction) is at or above gradePercent
   */
  static boolean isSteep(double distance, double delta_h, double gradePercent) {
    return gradePercent > 0. && distance > 0. && delta_h > 0. && 100. * delta_h / distance >= gradePercent;
  }

  /**
   * Cumulative penalty for a run of the given length (equivalent metres).
   * A hard limit below the soft limit is raised to the soft limit, and a hard
   * penalty below the soft penalty is raised to it, so the function stays convex
   * (which keeps the dominance test in StdPath conservative).
   */
  static double excess(double length, double limit, double penalty, double hardLimit, double hardPenalty) {
    double cost = 0.;
    double soft = Math.max(0., Math.min(length, hardLimit > 0. ? Math.max(hardLimit, limit) : length) - limit);
    cost += penalty * soft;
    if (hardLimit > 0.) {
      double hard = Math.max(hardLimit, limit);
      if (length > hard) {
        cost += Math.max(hardPenalty, penalty) * (length - hard);
      }
    }
    return cost;
  }

  /**
   * Penalty for one steep section of length distance that extends a run of length run.
   */
  static double sectionPenalty(double run, double distance, double limit, double penalty, double hardLimit, double hardPenalty) {
    double c = excess(run + distance, limit, penalty, hardLimit, hardPenalty)
      - excess(run, limit, penalty, hardLimit, hardPenalty);
    return c > 0. ? c : 0.;
  }
}
