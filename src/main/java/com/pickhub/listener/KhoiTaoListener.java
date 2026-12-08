package com.pickhub.listener;

import com.pickhub.repository.impl.ThanhVienRepository;
import com.pickhub.util.HibernateUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Khoi tao ket noi database ngay khi Tomcat chay (loi cau hinh bao ngay luc khoi dong) va dong lai khi tat. */
@WebListener
public class KhoiTaoListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent su) {
        System.out.println("PickHub POS: da ket noi database - " + HibernateUtil.getSessionFactory());
        try {
            new ThanhVienRepository().layHoacTaoVangLai();      // seed khach vang lai (khong can chay SQL)
        } catch (RuntimeException loi) {
            System.out.println("PickHub POS: chua tao duoc khach vang lai - " + loi.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent su) {
        HibernateUtil.getSessionFactory().close();
    }
}
