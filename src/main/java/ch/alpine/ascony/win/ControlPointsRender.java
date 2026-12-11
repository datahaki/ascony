// code by jph
package ch.alpine.ascony.win;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.ascony.dat.Se2Pos;
import ch.alpine.ascony.dis.ManifoldDisplay;
import ch.alpine.ascony.ren.ColorPairs;
import ch.alpine.ascony.ren.LeversRender;
import ch.alpine.bridge.col.ColorPair;
import ch.alpine.bridge.gfx.GeometricLayer;
import ch.alpine.bridge.gfx.RenderInterface;
import ch.alpine.sophis.crv.d2.Extract2D;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.alg.Insert;
import ch.alpine.tensor.alg.VectorQ;
import ch.alpine.tensor.mat.re.Det;
import ch.alpine.tensor.nrm.Vector2Norm;
import ch.alpine.tensor.sca.Abs;
import ch.alpine.tensor.sca.pow.Sqrt;

class ControlPointsRender implements RenderInterface {
  /** mouse snaps 20 pixel to control points */
  private static final Scalar PIXEL_THRESHOLD = RealScalar.of(20.0);
  /** refined points */
  private static final Stroke STROKE = new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] { 3 }, 0);

  private class Midpoints {
    private final ManifoldDisplay manifoldDisplay = controlPointsInterface.manifoldDisplay();
    private final Tensor midpoints;
    private final int index;

    Midpoints() {
      midpoints = ControlInsertions.of(manifoldDisplay.geodesicSpace(), getGeodesicControlPoints());
      Tensor mouse = controlPointsInterface.mouseSe2CState();
      Tensor mouse_dist = Tensor.of(midpoints.stream() //
          .map(manifoldDisplay::point2xy) //
          .map(mouse.extract(0, 2)::subtract) //
          .map(Vector2Norm::of));
      Optional<ArgMinValue> argMinValue = ArgMinValue.of(mouse_dist);
      index = argMinValue.map(ArgMinValue::index).orElseThrow();
    }

    Tensor closestXY() {
      return manifoldDisplay.point2xy(midpoints.get(index));
    }
  }

  final MouseAdapter mouseAdapter = new MouseAdapter() {
    @Override
    public void mousePressed(MouseEvent mouseEvent) {
      if (!isPositioningEnabled())
        return;
      Tensor mouse = controlPointsInterface.mouseSe2CState();
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        if (isPositioningOngoing()) {
          min_index = null; // release
        } else {
          Tensor mouse_dist = Tensor.of(controlPointsSe2.points_se2().stream() //
              .map(mouse::subtract) //
              .map(Extract2D.FUNCTION) //
              .map(Vector2Norm::of));
          Optional<ArgMinValue> argMinValue = ArgMinValue.of(mouse_dist, getPositioningThreshold());
          min_index = argMinValue.map(ArgMinValue::index).orElse(null);
          if (!isPositioningOngoing() && controlPointsInterface.controlPointType().addRemove()) {
            // insert
            if (controlPointsSe2.length() < 2 || !controlPointsInterface.controlPointType().indicateMidpoint()) {
              controlPointsSe2.points_se2().append(mouse.copy());
              min_index = controlPointsSe2.length() - 1;
            } else {
              Midpoints midpoints = new Midpoints();
              controlPointsSe2 = new Se2Pos(Insert.of(controlPointsSe2.points_se2(), mouse, midpoints.index));
              min_index = midpoints.index;
            }
          }
        }
        break;
      case MouseEvent.BUTTON3: // remove point
        if (controlPointsInterface.controlPointType().addRemove()) {
          if (!isPositioningOngoing()) {
            Tensor mouse_dist = Tensor.of(controlPointsSe2.points_se2().stream() //
                .map(mouse::subtract) //
                .map(Extract2D.FUNCTION) //
                .map(Vector2Norm::of));
            Optional<ArgMinValue> argMinValue = ArgMinValue.of(mouse_dist, getPositioningThreshold());
            min_index = argMinValue.map(ArgMinValue::index).orElse(null);
          }
          if (isPositioningOngoing()) {
            controlPointsSe2 = new Se2Pos(Drop.index(controlPointsSe2.points_se2(), min_index));
            min_index = null;
          }
        }
        break;
      default:
      }
    }
  };
  private final ControlPointsInterface controlPointsInterface;
  private Se2Pos controlPointsSe2 = new Se2Pos(Tensors.empty());
  /** min_index is non-null while the user drags a control points */
  private Integer min_index = null;
  private boolean mousePositioning = true;

  public ControlPointsRender(ControlPointsInterface controlPointsInterface) {
    this.controlPointsInterface = controlPointsInterface;
  }

  @Override
  public void render(GeometricLayer geometricLayer, Graphics2D graphics) {
    ManifoldDisplay manifoldDisplay = controlPointsInterface.manifoldDisplay();
    if (!isPositioningEnabled())
      return;
    Tensor mouse = controlPointsInterface.mouseSe2CState();
    if (isPositioningOngoing())
      controlPointsSe2.points_se2().set(mouse, min_index);
    else {
      Tensor mouse_dist = Tensor.of(controlPointsSe2.points_se2().stream() //
          .map(mouse::subtract) //
          .map(Extract2D.FUNCTION) //
          .map(Vector2Norm::of));
      Optional<ArgMinValue> argMinValue = ArgMinValue.of(mouse_dist, getPositioningThreshold());
      Optional<Scalar> value = argMinValue.map(ArgMinValue::value);
      final boolean hold = value.isPresent() && isPositioningEnabled();
      ColorPair colorPair = hold ? ColorPairs.MOVEOFFER : ColorPairs.INSERTION;
      graphics.setColor(colorPair.fill());
      Tensor posit = mouse;
      if (hold) {
        graphics.setStroke(new BasicStroke(2f));
        Tensor closest = controlPointsSe2.points_se2().get(argMinValue.map(ArgMinValue::index).orElseThrow());
        graphics.draw(geometricLayer.toPath2D(Tensors.of(mouse, closest)));
        posit.set(closest.get(0), 0);
        posit.set(closest.get(1), 1);
      }
      manifoldDisplay.showPoints(colorPair, RealScalar.ONE, Tensors.of(manifoldDisplay.xya2point(posit))) //
          .render(geometricLayer, graphics);
      if (!hold && Tensors.nonEmpty(controlPointsSe2.points_se2()) && controlPointsInterface.controlPointType().indicateMidpoint()) {
        graphics.setColor(Color.RED);
        graphics.setStroke(STROKE);
        // TODO visualization can be enhanced
        graphics.draw(geometricLayer.toLine2D(mouse, new Midpoints().closestXY()));
        graphics.setStroke(new BasicStroke());
      }
    }
    if (controlPointsInterface.controlPointType().draw()) {
      LeversRender leversRender = LeversRender.of( //
          manifoldDisplay, getGeodesicControlPoints(), null, geometricLayer, graphics);
      leversRender.renderSequence();
      if (controlPointsInterface.controlPointType().equals(ControlPointType.CURVYCURV))
        leversRender.renderIndexP();
    }
  }

  /** when positioning is disabled, the mouse position is not indicated graphically
   * 
   * @param enabled */
  void setPositioningEnabled(boolean enabled) {
    if (!enabled)
      min_index = null;
    mousePositioning = enabled;
  }

  /** @return */
  boolean isPositioningEnabled() {
    return mousePositioning;
  }

  /** @return whether user is currently dragging a control point */
  boolean isPositioningOngoing() {
    return Objects.nonNull(min_index);
  }

  Scalar getPositioningThreshold() {
    return PIXEL_THRESHOLD.divide(Sqrt.FUNCTION.apply(Abs.FUNCTION.apply(Det.of(controlPointsInterface.model2Pixel()))));
  }

  /** @param control points as matrix of dimensions N x 3 */
  void setControlPointsSe2(Tensor control) {
    min_index = null;
    this.controlPointsSe2 = new Se2Pos(Tensor.of(control.stream() //
        .map(VectorQ.requireLength(3)) //
        .map(Tensor::copy)));
  }

  /** @return control points as matrix of dimensions N x 3 */
  Tensor getControlPointsSe2() {
    return controlPointsSe2.points_se2();
  }

  /** @return control points for selected {@link ManifoldDisplay} */
  Tensor getGeodesicControlPoints() {
    return getGeodesicControlPoints(0, Integer.MAX_VALUE);
  }

  /** @param skip
   * @param maxSize
   * @return */
  Tensor getGeodesicControlPoints(int skip, int maxSize) {
    return controlPointsSe2.getGeodesicControlPoints(controlPointsInterface.manifoldDisplay(), skip, maxSize);
  }
}
