package com.pickhub.entity;

import jakarta.persistence.*;

/** Cau hinh chung dang khoa - gia tri (vd GIA_TRI_1_DIEM = 1000). */
@Entity
@Table(name = "CauHinhHeThong")
public class CauHinhHeThong {

    @Id
    private String khoa;

    private String giaTri;

    private String moTa;

    // ===== getter / setter viet tuong minh (khong dung Lombok) =====
    public String getKhoa() {
        return khoa;
    }

    public void setKhoa(String khoa) {
        this.khoa = khoa;
    }

    public String getGiaTri() {
        return giaTri;
    }

    public void setGiaTri(String giaTri) {
        this.giaTri = giaTri;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}
