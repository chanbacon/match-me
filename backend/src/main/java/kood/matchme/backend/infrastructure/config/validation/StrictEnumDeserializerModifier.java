package kood.matchme.backend.infrastructure.config.validation;

import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.BeanDescription.Supplier;
import tools.jackson.databind.deser.ValueDeserializerModifier;

public class StrictEnumDeserializerModifier extends ValueDeserializerModifier {

  @SuppressWarnings({ "rawtypes", "unchecked" })
  @Override
  public ValueDeserializer<?> modifyEnumDeserializer(DeserializationConfig config, JavaType type, Supplier beanDescRef,
      ValueDeserializer<?> deserializer) {
    return new StrictEnumDeserializer(type.getRawClass());
  }

}