// code by jph
package ch.alpine.ascony.win;

import java.util.ArrayList;
import java.util.List;

import ch.alpine.sophus.api.GeodesicSpace;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.alg.AdjacentReduce;
import ch.alpine.tensor.alg.Last;

/** creates sequence of end points and midpoints
 * 
 * {1, 2, 3} -> {1, 3/2, 5/2, 3} */
enum ControlInsertions {
  ;
  /** @param geodesicSpace
   * @param tensor
   * @return */
  public static Tensor of(GeodesicSpace geodesicSpace, Tensor tensor) {
    if (Tensors.isEmpty(tensor))
      return Tensors.empty();
    List<Tensor> list = new ArrayList<>(tensor.length() + 1);
    list.add(tensor.get(0));
    new AdjacentReduce(geodesicSpace::midpoint).apply(tensor).stream() //
        .forEach(list::add);
    if (1 < tensor.length())
      list.add(Last.of(tensor));
    return Unprotect.using(list);
  }
}
