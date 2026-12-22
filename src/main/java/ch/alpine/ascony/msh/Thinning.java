// code by jph
package ch.alpine.ascony.msh;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.alpine.extern.Integers;
import ch.alpine.tensor.Tensor;

/** Careful: this is not Mathematica::Thinning */
public enum Thinning {
  ;
  /** @param tensor
   * @param stride positive
   * @return
   * @throws exception */
  public static Tensor of(Tensor tensor, int stride) {
    int length = tensor.length() / stride;
    return Tensor.of(stream(tensor, stride), length);
  }

  public static Stream<Tensor> stream(Tensor tensor, int stride) {
    Integers.requirePositive(stride);
    int length = tensor.length() / stride;
    return IntStream.iterate(0, i -> i + stride) //
        .limit(length) //
        .mapToObj(tensor::get);
  }

  /** @param forward
   * @param dx
   * @param dy
   * @return list of references, i.e. NOT copies to input array */
  public static Tensor flatten(Tensor[][] forward, int dx, int dy) {
    return Tensor.wrap(IntStream.iterate(0, i -> i + dx) //
        .limit(forward.length / dx) //
        .boxed() //
        .flatMap(i -> IntStream.iterate(0, j -> j + dy) //
            .limit(forward[i].length / dy) //
            .mapToObj(j -> forward[i][j]))
        .toList());
  }
}
