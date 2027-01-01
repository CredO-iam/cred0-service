package io.cred0.core.groups;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import io.cred0.core.groups.api.GroupRequestDto;
import io.cred0.core.groups.api.GroupResponseDto;
import io.cred0.core.groups.mappers.GroupEntityMapper;
import io.cred0.core.groups.persistence.GroupEntity;
import io.cred0.core.roles.persistence.RoleEntity;
import io.cred0.core.users.persistence.UserEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupEntityMapperTest {

    @Test
    void fromRequestMapsCommonFields() {
        GroupRequestDto request = new GroupRequestDto("  admins  ", "  internal admins  ", null, null);

        GroupEntity entity = GroupEntityMapper.fromRequest(request);

        assertEquals("admins", entity.getName());
        assertEquals("internal admins", entity.getDescription());
    }

    @Test
    void onlyResponseWithRelationsIncludesRelationshipIds() {
        UUID userId = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();

        UserEntity user = new UserEntity();
        user.setId(userId);
        RoleEntity role = new RoleEntity();
        role.setId(roleId);

        GroupEntity entity = new GroupEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("admins");
        entity.setDescription("internal admins");
        entity.setCreatedTimestamp(100L);
        entity.setLastModifiedTimestamp(200L);
        entity.setUsers(Set.of(user));
        entity.setRoles(Set.of(role));

        GroupResponseDto basic = GroupEntityMapper.toResponseDto(entity);
        GroupResponseDto expanded = GroupEntityMapper.toResponseDtoWithRelations(entity);

        assertEquals(List.of(), basic.userIds());
        assertEquals(List.of(), basic.roleIds());
        assertEquals(List.of(userId), expanded.userIds());
        assertEquals(List.of(roleId), expanded.roleIds());
    }
}
