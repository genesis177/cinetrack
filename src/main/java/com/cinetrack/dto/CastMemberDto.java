package com.cinetrack.dto;

import com.cinetrack.entity.CastMember;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CastMemberDto {
    private Long id;
    private String personName;
    private String characterName;
    private CastMember.CastRole castRole;
    private String photoUrl;
    private Integer orderIndex;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateCastMemberRequest {
        @NotBlank @Size(max = 150)
        private String personName;

        @Size(max = 150)
        private String characterName;

        @NotNull
        private CastMember.CastRole castRole;

        @Size(max = 500)
        private String photoUrl;

        private Integer orderIndex;
    }
}