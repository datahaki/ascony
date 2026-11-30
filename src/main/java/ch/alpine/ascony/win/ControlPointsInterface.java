// code by jph
package ch.alpine.ascony.win;

import ch.alpine.ascony.dis.ManifoldDisplay;
import ch.alpine.tensor.Tensor;

public interface ControlPointsInterface {
  ManifoldDisplay manifoldDisplay();

  Tensor mouseSe2CState();

  ControlPointType controlPointType();

  Tensor model2Pixel();
}
