package kood.matchme.backend.application.service.seed;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class RandomExtensions {

  public static <T> T random(List<T> list) {
    return list.get(SeederService.random().nextInt(list.size()));
  }

  public static <T> List<T> randoms(List<T> list, int maxAmount) {
    var amount = SeederService.random().nextInt(Math.min(1, list.size()), Math.min(maxAmount, list.size()));
    return Stream
        .generate(() -> random(list))
        .limit(amount)
        .toList();
  }

  public static <T> List<T> randoms(List<T> list) {
    return randoms(list, list.size());
  }

  public static <T> T random(T[] array) {
    var list = Arrays.asList(array);
    return random(list);
  }

  public static <T> List<T> randoms(T[] array) {
    var list = Arrays.asList(array);
    return randoms(list);
  }

}
