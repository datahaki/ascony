// code by jph, gjoel
package ch.alpine.ascony.win;

import javax.swing.JButton;

import ch.alpine.ascony.dis.ManifoldDisplay;
import ch.alpine.ascony.dis.ManifoldDisplays;
import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.gfx.GeometricComponent;
import ch.alpine.sophis.crv.dub.DubinsGenerator;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;

/** class is used in other projects outside of owl */
public abstract class ControlPointsDemo extends ManifoldDisplayDemo implements ControlPointsInterface {
  private final ControlPointsRender controlPointsRender = new ControlPointsRender(this);

  protected ControlPointsDemo(Object... objects) {
    super(objects);
    final GeometricComponent geometricComponent = geometricComponent();
    geometricComponent.addMouseListener(controlPointsRender.mouseAdapter);
    geometricComponent.addMouseMotionListener(controlPointsRender.mouseAdapter);
    geometricComponent.addRenderInterface(controlPointsRender);
    if (controlPointType().addRemove()) {
      AwtUtil.addSeparator(jToolBar());
      JButton jButton = new JButton("clear");
      jButton.addActionListener(_ -> controlPointsRender.setControlPointsSe2(Tensors.empty()));
      jToolBar().add(jButton);
    }
    {
      boolean hasSe2 = permitted_manifoldDisplays().stream().map(ManifoldDisplays::manifoldDisplay) //
          .filter(ManifoldDisplay::isDubins).findAny().isPresent();
      boolean curvyc = controlPointType().equals(ControlPointType.CURVYCURV);
      if (hasSe2 && curvyc) {
        JButton jButton = new JButton("dubins");
        jButton.setToolTipText("project control points to dubins path");
        jButton.addActionListener(_ -> {
          if (manifoldDisplay().isDubins())
            controlPointsRender.setControlPointsSe2( //
                DubinsGenerator.project(controlPointsRender.getControlPointsSe2()));
        });
        jToolBar().add(jButton);
      }
    }
    geometricComponent.addRenderInterface(controlPointsRender);
  }

  @Override
  public abstract ControlPointType controlPointType();

  public final boolean isPositioningOngoing() {
    return controlPointsRender.isPositioningOngoing();
  }

  public final void setPositioningEnabled(boolean enabled) {
    controlPointsRender.setPositioningEnabled(enabled);
  }

  /** @return control points as matrix of dimensions N x 3 */
  public final Tensor getControlPointsSe2() {
    return controlPointsRender.getControlPointsSe2();
  }

  /** @param control points as matrix of dimensions N x 3 */
  public final void setControlPointsSe2(Tensor control) {
    controlPointsRender.setControlPointsSe2(control);
  }

  /** @return control points for selected {@link ManifoldDisplay} */
  public final Tensor getGeodesicControlPoints() {
    return controlPointsRender.getGeodesicControlPoints();
  }

  /** @param points */
  public final void setGeodesicControlPoints(Tensor points) {
    setControlPointsSe2(TensorMap.of(manifoldDisplay().point2xya(), points));
  }

  @Override
  public final Tensor mouseSe2CState() {
    return geometricComponent().getMouseSe2CState();
  }

  @Override
  public final Tensor model2Pixel() {
    return geometricComponent().getModel2Pixel();
  }
}
