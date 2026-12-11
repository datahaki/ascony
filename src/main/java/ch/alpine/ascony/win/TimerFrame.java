// code by jph
package ch.alpine.ascony.win;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Duration;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.ColumnPanel;
import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.gfx.GeometricComponent;
import ch.alpine.bridge.pro.CopyExportToolbar;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.tensor.Throw;

public class TimerFrame extends JFrame {
  /** frame with repaint rate of 20[Hz] */
  public static final ThreadLocal<Duration> THREAD_LOCAL = ThreadLocal.withInitial(() -> Duration.ofMillis(50));

  record TTWrap(TimerTask task, long delay, long period) {
    public void schedule(Timer timer) {
      timer.schedule(task, delay, period);
    }
  }

  private final JSplitPane jSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
  protected final ColumnPanel columnPanel = new ColumnPanel();
  private final JPanel jPanel = new JPanel(new BorderLayout());
  private final GeometricComponent geometricComponent = new GeometricComponent();
  private final List<TTWrap> list = new LinkedList<>();
  /** timer thread will be creates only as frame is set
   * to visible and canceled as frame is disposed */
  private Timer timer = null;

  /** frame with repaint rate of 20[Hz] */
  public TimerFrame() {
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jPanel.add(geometricComponent, BorderLayout.CENTER);
    jSplitPane.setContinuousLayout(true);
    jSplitPane.setRightComponent(jPanel);
    {
      JPanel editor = new JPanel(new BorderLayout());
      editor.add(BorderLayout.NORTH, CopyExportToolbar.of(jSplitPane));
      JScrollPane jScrollPane = FieldsEditorParam.GLOBAL.createJScrollPane(columnPanel);
      editor.add(BorderLayout.CENTER, jScrollPane);
      jSplitPane.setLeftComponent(editor);
      // panelFieldsEditor.addUniversalListener(() -> receive(function.get()));
      // panelFieldsEditor.updateJComponents();
      jSplitPane.setDividerSize(FieldsEditorParam.GLOBAL.jSplitPane_dividerSize);
    }
    setContentPane(jSplitPane);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowOpened(WindowEvent e) {
        Throw.unless(Objects.isNull(timer));
        timer = new Timer();
        list.forEach(ttWrap -> ttWrap.schedule(timer));
        list.clear();
        // periodic task for rendering
        TimerTask timerTask = new TimerTask() {
          @Override
          public void run() {
            geometricComponent.repaint();
          }
        };
        timer.schedule(timerTask, 100, THREAD_LOCAL.get().toMillis());
        geometricComponent.showTimings();
      }
    });
    // DO NOT SIMPLIFY THIS LINE !!!
    // the object "timer" is a mutable field !
    WindowClosed.runs(this, () -> timer.cancel());
  }

  public final GeometricComponent geometricComponent() {
    return geometricComponent;
  }

  private boolean north_available = true;

  protected final void addNorth(JComponent jComponent) {
    Throw.unless(north_available);
    north_available = false;
    jPanel.add(jComponent, BorderLayout.NORTH);
  }

  public final void close() {
    setVisible(false);
    dispose();
  }

  /** allows to schedule tasks before the window is opened, and before the timer is started
   * 
   * @param task
   * @param delay
   * @param period */
  public void timer_schedule(TimerTask task, long delay, long period) {
    TTWrap ttWrap = new TTWrap(task, delay, period);
    if (Objects.nonNull(timer))
      ttWrap.schedule(timer);
    else
      list.add(ttWrap);
  }
}
