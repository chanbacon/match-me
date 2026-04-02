package kood.matchme.backend.domain.model.valueobject;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * How communicative is person where 0 means person does not like to talk at
 * all.
 */
public record TalkativeLevel(
    @Min(MIN_TALKATIVE_LEVEL) @Max(MAX_TALKATIVE_LEVEL) int level) {

  public static final int MIN_TALKATIVE_LEVEL = 0;
  public static final int MAX_TALKATIVE_LEVEL = 7;

}
