package com.autocare.autocare_hub.config;

import com.autocare.autocare_hub.model.ServiceCategory;
import com.autocare.autocare_hub.model.ServiceItem;
import com.autocare.autocare_hub.repository.ServiceItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ServiceItemRepository serviceItemRepository;

    public DataSeeder(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    @Override
    public void run(String... args) {
        if (serviceItemRepository.count() == 0) {
            serviceItemRepository.saveAll(List.of(
                    new ServiceItem(
                            "Замена моторного масла",
                            "Слив старого масла, установка нового масляного фильтра и заливка синтетики 5W-30.",
                            ServiceCategory.STO, new BigDecimal("12000.00"), 40
                    ),
                    new ServiceItem(
                            "Сезонный шиномонтаж (R16–R18)",
                            "Снятие, перебортовка, балансировка всех 4 колёс и проверка давления.",
                            ServiceCategory.STO, new BigDecimal("14000.00"), 50
                    ),
                    new ServiceItem(
                            "Выездной запуск двигателя (прикур)",
                            "Приезд мастера в пределах города с пусковым устройством и диагностикой АКБ.",
                            ServiceCategory.MOBILE, new BigDecimal("7000.00"), 25
                    ),
                    new ServiceItem(
                            "Выездная замена колеса",
                            "Помощь при проколе на дороге: установка запаски или временный ремонт шины.",
                            ServiceCategory.MOBILE, new BigDecimal("6000.00"), 30
                    ),
                    new ServiceItem(
                            "Компьютерная диагностика OBD-II",
                            "Считывание ошибок двигателя, ABS и электроники с расшифровкой на СТО.",
                            ServiceCategory.STO, new BigDecimal("6500.00"), 30
                    ),
                    new ServiceItem(
                            "Комплект фильтров (масляный + воздушный)",
                            "Качественные расходники под ваш автомобиль с доставкой или установкой на СТО.",
                            ServiceCategory.CONSUMABLES, new BigDecimal("9500.00"), 10
                    )
            ));
        }
    }
}