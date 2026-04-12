package kood.matchme.backend.infrastructure.adapter.search;

import java.util.Comparator;
import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.CityEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.CityJpaRepository;
import lombok.RequiredArgsConstructor;

/**
 * Performs search using Levenshtein distance. Loads all cities from databse and
 * searches for mathes in memory
 */
@Primary
@Service
@RequiredArgsConstructor
public class LevenshteinCitySearchService implements CitySearchByNameCase {

  private final CityJpaRepository cityRepository;

  @Override
  @Transactional(readOnly = true)
  public List<CityEntity> findByName(String name) {
    return cityRepository.findAll().parallelStream()
        .sorted(Comparator.comparingInt(city -> levenshtein(city.getName(), name)))
        .limit(10)
        .toList();
  }

  private static int levenshtein(String s1, String s2) {
    if (s1 == null || s2 == null)
      return Integer.MAX_VALUE;

    String str1 = s1.toLowerCase();
    String str2 = s2.toLowerCase();

    int[][] dp = new int[str1.length() + 1][str2.length() + 1];

    for (int i = 0; i <= str1.length(); i++) {
      for (int j = 0; j <= str2.length(); j++) {
        if (i == 0) {
          dp[i][j] = j;
        } else if (j == 0) {
          dp[i][j] = i;
        } else {
          int cost = (str1.charAt(i - 1) == str2.charAt(j - 1)) ? 0 : 1;
          dp[i][j] = Math.min(Math.min(
              dp[i - 1][j] + 1,
              dp[i][j - 1] + 1),
              dp[i - 1][j - 1] + cost);
        }
      }
    }
    return dp[str1.length()][str2.length()];
  }

}
