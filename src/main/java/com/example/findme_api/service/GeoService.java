package com.example.findme_api.service;

import com.example.findme_api.dto.geo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GeoService {
    
    private static final List<String> CAMEROON_CITIES = Arrays.asList(
            "Douala", "Yaoundé", "Bafoussam", "Garoua", "Bamenda", 
            "Bertoua", "Ngaoundéré", "Maroua", "Kribi", "Limbé"
    );
    
    public CountryResponse getCountries() {
        CountryResponse.Country cameroon = CountryResponse.Country.builder()
                .code("CM")
                .name("Cameroun")
                .flag("🇨🇲")
                .phonePrefix("+237")
                .build();
        
        return CountryResponse.builder()
                .countries(Arrays.asList(cameroon))
                .build();
    }
    
    public CityResponse getCities() {
        return CityResponse.builder()
                .country("Cameroun")
                .countryCode("CM")
                .cities(getCameroonCities())
                .build();
    }
    
    public ReverseGeocodingResponse reverseGeocode(BigDecimal lat, BigDecimal lng) {
        return ReverseGeocodingResponse.builder()
                .country("Cameroun")
                .countryCode("CM")
                .city("Douala")
                .region("Littoral")
                .district("Akwa")
                .street("Rue Alfred Saker")
                .postalCode("BP 2858")
                .gps(ReverseGeocodingResponse.GpsCoordinates.builder()
                        .latitude(lat)
                        .longitude(lng)
                        .build())
                .build();
    }
    
    private List<CityResponse.City> getCameroonCities() {
        return Arrays.asList(
                createCity("dla", "Douala", "Littoral", 
                        new BigDecimal("4.0511"), new BigDecimal("9.7679"),
                        Arrays.asList("Akwa", "Bonanjo", "Bali", "Deido", "New Bell", "Bonaberi", 
                                    "Makepe", "Logbessou", "Kotto", "Ndokotti", "Bonapriso", "Bepanda", "PK", "Nyalla")),
                createCity("yao", "Yaoundé", "Centre",
                        new BigDecimal("3.848"), new BigDecimal("11.5021"),
                        Arrays.asList("Bastos", "Nlongkak", "Mvan", "Essos", "Nkol-Eton", "Mvog-Ada",
                                    "Biyem-Assi", "Mendong", "Obili", "Melen", "Emombo", "Ekoudou", "Omnisport")),
                createCity("baf", "Bafoussam", "Ouest",
                        new BigDecimal("5.4737"), new BigDecimal("10.4179"),
                        Arrays.asList("Tamdja", "Kamkop", "Djeleng", "Tougang", "Famla", "Ngouache", "Bamendjou")),
                createCity("gar", "Garoua", "Nord",
                        new BigDecimal("9.301"), new BigDecimal("13.3921"),
                        Arrays.asList("Yelwa", "Lopere", "Bocklé", "Marouaré", "Roumdé Adjia")),
                createCity("bam", "Bamenda", "Nord-Ouest",
                        new BigDecimal("5.9631"), new BigDecimal("10.1591"),
                        Arrays.asList("Up Station", "Commercial Avenue", "Nkwen", "Mile 4", "Cow Street", "Old Town")),
                createCity("ber", "Bertoua", "Est",
                        new BigDecimal("4.5797"), new BigDecimal("13.6846"),
                        Arrays.asList("Haoussa", "Mokolo", "Gbiti")),
                createCity("ngo", "Ngaoundéré", "Adamaoua",
                        new BigDecimal("7.3227"), new BigDecimal("13.584"),
                        Arrays.asList("Dang", "Burkina", "Joli Soir", "Ngaoundéré Centre")),
                createCity("mba", "Maroua", "Extrême-Nord",
                        new BigDecimal("10.5908"), new BigDecimal("14.3159"),
                        Arrays.asList("Domayo", "Hardé", "Kakataré", "Zokok")),
                createCity("kri", "Kribi", "Sud",
                        new BigDecimal("2.9394"), new BigDecimal("9.9076"),
                        Arrays.asList("Centre ville", "Mpalla", "Talla", "Ngoye")),
                createCity("lim", "Limbé", "Sud-Ouest",
                        new BigDecimal("4.0154"), new BigDecimal("9.2003"),
                        Arrays.asList("Down Beach", "Molyko", "Mile 4", "Bota"))
        );
    }
    
    private CityResponse.City createCity(String id, String name, String region, 
                                         BigDecimal lat, BigDecimal lng, List<String> districts) {
        return CityResponse.City.builder()
                .id(id)
                .name(name)
                .region(region)
                .gps(CityResponse.City.GpsCoordinates.builder()
                        .latitude(lat)
                        .longitude(lng)
                        .build())
                .districts(districts)
                .build();
    }
}
