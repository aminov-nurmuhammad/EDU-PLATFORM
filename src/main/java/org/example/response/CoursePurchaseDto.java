package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.CoursePurchase;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoursePurchaseDto {
    private Long id;
    private Long buyerId;
    private Long courseId;
    private BigDecimal price;
    private Instant purchasedAt;
    private Long teacherSnapshotId;
    private String teacherSnapshotName;

    public static CoursePurchaseDto fromEntity(CoursePurchase p) {
        return CoursePurchaseDto.builder().id(p.getId()).buyerId(p.getBuyer().getId()).courseId(p.getCourse().getId()).price(p.getPrice()).purchasedAt(p.getPurchasedAt()).teacherSnapshotId(p.getTeacherSnapshotId()).teacherSnapshotName(p.getTeacherSnapshotName()).build();
    }
}
