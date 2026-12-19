// code by jph
package ch.alpine.ascony.win;

import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;

import ch.alpine.ascony.dis.ManifoldDisplays;
import ch.alpine.bridge.gfx.GeometricComponent;
import ch.alpine.bridge.io.ConsoleLogger;
import ch.alpine.bridge.pro.SanityCheckRunProvider;
import ch.alpine.bridge.pro.WindowProvider;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.ref.util.RandomFieldsAssignment;

/** DO NOT USE IN THE APPLICATION LAYER */
public class SanityCheckAscony extends SanityCheckRunProvider {
  private final int limit;

  public SanityCheckAscony(int limit) {
    this.limit = limit;
  }

  @Override
  protected void check(WindowProvider windowProvider) {
    if (windowProvider instanceof AbstractDemo abstractDemo) {
      subcheck(windowProvider);
      RandomFieldsAssignment.of(abstractDemo.objectsParam).randomize(limit) //
          .forEach(obj -> {
            ConsoleLogger.INFO.github(ObjectProperties.list(obj));
            subcheck(windowProvider);
          });
    } else
      subcheck(windowProvider);
  }

  private void subcheck(WindowProvider windowProvider) {
    if (windowProvider instanceof ManifoldDisplayDemo manifoldDisplayDemo)
      checkDemo(manifoldDisplayDemo);
    else
      super.check(windowProvider);
  }

  private static void checkDemo(ManifoldDisplayDemo manifoldDisplayDemo) {
    Window window = manifoldDisplayDemo.getWindow();
    window.setSize(SIZE, SIZE);
    GeometricComponent geometricComponent = manifoldDisplayDemo.geometricComponent();
    geometricComponent.setSize(SIZE, SIZE);
    BufferedImage bufferedImage = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = bufferedImage.createGraphics();
    manifoldDisplayDemo.getWindow().setSize(SIZE, SIZE);
    for (ManifoldDisplays manifoldDisplays : manifoldDisplayDemo.permitted_manifoldDisplays())
      try {
        manifoldDisplayDemo.setManifoldDisplay(manifoldDisplays);
        for (Object object : manifoldDisplayDemo.objectsParam.objects)
          manifoldDisplayDemo.fieldsEditor(object).notifyUniversalListeners();
        geometricComponent.printAll(graphics);
      } catch (Exception exception) {
        ConsoleLogger.SEVERE.github( //
            manifoldDisplayDemo.getClass().getName() + " :: " + //
                manifoldDisplays + " :: " + //
                ObjectProperties.list(manifoldDisplayDemo.objectsParam));
        graphics.dispose();
        exception.printStackTrace();
        throw exception;
      }
    graphics.dispose();
  }
}
