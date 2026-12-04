package btools.router;

import org.junit.Assert;
import org.junit.Test;

public class ClimbRunTest {

  // 10 % grade, 200 m soft limit at penalty 1.0, 500 m hard limit at penalty 5.0
  private static final double LIMIT = 200., PEN = 1., HARD = 500., HPEN = 5.;

  @Test
  public void steepThreshold() {
    Assert.assertTrue(ClimbRun.isSteep(100., 10., 10.));     // exactly 10 %
    Assert.assertFalse(ClimbRun.isSteep(100., 9.9, 10.));
    Assert.assertFalse(ClimbRun.isSteep(100., -20., 10.));   // descent
    Assert.assertFalse(ClimbRun.isSteep(100., 50., 0.));     // grade 0 disables the feature
    Assert.assertFalse(ClimbRun.isSteep(0., 5., 10.));       // zero length
  }

  @Test
  public void noPenaltyBelowLimit() {
    Assert.assertEquals(0., ClimbRun.excess(0., LIMIT, PEN, HARD, HPEN), 1e-9);
    Assert.assertEquals(0., ClimbRun.excess(200., LIMIT, PEN, HARD, HPEN), 1e-9);
  }

  @Test
  public void softTierIsLinearBeyondLimit() {
    Assert.assertEquals(100., ClimbRun.excess(300., LIMIT, PEN, HARD, HPEN), 1e-9);
    Assert.assertEquals(2.5 * 100., ClimbRun.excess(300., LIMIT, 2.5, HARD, HPEN), 1e-9);
  }

  @Test
  public void hardTierAppliesBeyond500() {
    // 300 m soft (1.0 each) + 200 m hard (5.0 each)
    Assert.assertEquals(300. + 1000., ClimbRun.excess(700., LIMIT, PEN, HARD, HPEN), 1e-9);
  }

  @Test
  public void noHardLimitMeansOnlySoftTier() {
    Assert.assertEquals(1000., ClimbRun.excess(1200., LIMIT, PEN, 0., HPEN), 1e-9);
  }

  @Test
  public void hardPenaltyBelowSoftIsRaised() {
    // hard penalty 0.5 is raised to the soft penalty 1.0, keeping the function convex
    Assert.assertEquals(300. + 200., ClimbRun.excess(700., LIMIT, PEN, HARD, 0.5), 1e-9);
  }

  @Test
  public void sectionsTelescopeToRunTotal() {
    // one 700 m run priced as a whole equals the sum of its sections
    double whole = ClimbRun.sectionPenalty(0., 700., LIMIT, PEN, HARD, HPEN);
    double split = 0.;
    double run = 0.;
    double[] sections = {50., 120., 30., 400., 100.};
    for (double d : sections) {
      split += ClimbRun.sectionPenalty(run, d, LIMIT, PEN, HARD, HPEN);
      run += d;
    }
    Assert.assertEquals(whole, split, 1e-9);
    Assert.assertEquals(1300., ClimbRun.excess(700., LIMIT, PEN, HARD, HPEN), 1e-9);
  }

  @Test
  public void shortClimbIsFreeLongClimbIsNot() {
    Assert.assertEquals(0., ClimbRun.sectionPenalty(0., 150., LIMIT, PEN, HARD, HPEN), 1e-9);
    Assert.assertEquals(100., ClimbRun.sectionPenalty(0., 300., LIMIT, PEN, HARD, HPEN), 1e-9);
  }

  @Test
  public void penaltyIsNonNegativeAndNonDecreasingInRunLength() {
    double prev = 0.;
    for (double run = 0.; run <= 1000.; run += 7.) {
      double c = ClimbRun.sectionPenalty(run, 7., LIMIT, PEN, HARD, HPEN);
      Assert.assertTrue(c >= 0.);
      Assert.assertTrue(c >= prev - 1e-9);   // convex: marginal penalty never decreases
      prev = c;
    }
  }
}
