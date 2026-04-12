package kood.matchme.backend.application.service.seed;

import java.util.List;

public interface SeedData {

  public static final List<String> MALE_NAMES = List.of(
      "Jaan", "Mikk", "Nicolas", "Ken", "Paul", "Vlad", "Jakob", "Matilde", "Silvar", "Otto-Kent", "Marcus",
      "Markus", "Erik", "Karl", "Kaarel", "Yegor", "Antero", "Seb");

  public static final List<String> FEMALE_NAMES = List.of(
      "Grete", "Lisa", "Laura", "Sandra", "Stacy", "Helena", "Anna Maria", "Kadri-Liis", "Triinu", "Britt",
      "Annaliisa", "Mia", "Anastasia", "Liisa", "Viktoria", "Riina", "Alice", "Lisette");

  public static final List<String> SURNAMES = List.of(
      "Tamm", "Saar", "Sepp", "Kask", "Mägi", "Kukk", "Rebane", "Koppel", "Karu", "Ilves", "Lepik", "Oja",
      "Ivanov", "Kuusk", "Kaasik", "Luik", "Raudsepp", "Vaher", "Kallas", "Lepp");

  public static final List<String> EMAIL_PROVIDERS = List.of("gmail.com", "outlook.com", "hotmail.com", "yahoo.com");

}
