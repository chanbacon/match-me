package kood.matchme.backend.infrastructure.mapper;

import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

import kood.matchme.backend.infrastructure.mapper.domain.IdMapper;
import kood.matchme.backend.infrastructure.mapper.helper.EntityReferenceMapper;
import kood.matchme.backend.infrastructure.mapper.helper.OptionalMapper;
import kood.matchme.backend.infrastructure.mapper.helper.UriMapper;
import kood.matchme.backend.infrastructure.mapper.valueobject.EmailMapper;
import kood.matchme.backend.infrastructure.mapper.valueobject.MessageContentMapper;
import kood.matchme.backend.infrastructure.mapper.valueobject.SearchRadiusMapper;
import kood.matchme.backend.infrastructure.mapper.valueobject.TalkativeLevelMapper;

@MapperConfig(componentModel = "spring", uses = {
    IdMapper.class,
    EntityReferenceMapper.class,
    UriMapper.class,
    OptionalMapper.class,
    SearchRadiusMapper.class,
    TalkativeLevelMapper.class,
    EmailMapper.class,
    MessageContentMapper.class,
}, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MappingConfig {

}
