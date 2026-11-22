// code by jph
package ch.alpine.ascony.crv;

import ch.alpine.bridge.fig.plt.PolygonPlot;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

public enum Box2D {
  ;
  public static final Tensor UNIT_SQUARE = PolygonPlot.polygon(xy(Clips.unit())).unmodifiable();
  public static final Tensor ABSOLUTE_ONE = PolygonPlot.polygon(xy(Clips.absoluteOne())).unmodifiable();

  /** @param clip
   * @return */
  public static CoordinateBoundingBox xy(Clip clip) {
    return CoordinateBoundingBox.of(clip, clip);
  }
}
