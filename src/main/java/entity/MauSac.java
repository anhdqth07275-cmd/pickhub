package entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "MauSac")
@Getter
@Setter
@NoArgsConstructor
public class MauSac extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maMauSac;

    private String tenMauSac;

    /** Ma mau Hex dang #RRGGBB (VD #000000 = Den). Dung de hien thi swatch va ghep vao ma hang. */
    private String maHex;

    /** CU: ma viet tat (BK, RD...). Giu lai trong DB cho ma hang cu, code moi khong dung nua. */
    private String maVietTat;

    private String trangThai;
}