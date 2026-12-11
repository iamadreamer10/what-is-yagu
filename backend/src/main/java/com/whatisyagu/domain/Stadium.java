package com.whatisyagu.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "stadium")
public class Stadium {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 300)
    private String note;

    /** 시설이 지어진 해 (D-093). 모르면 null. */
    @Column(name = "opened_year")
    private Integer openedYear;

    /** 좌석 수. 구단·구장 공식 값을 먼저, 없으면 검색한 값 (D-093). 모르면 null. */
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Roof roof;

    /** 구장 위치 (WGS84). 지도 핀과 카카오맵 링크에 쓴다 (D-095). 모르면 null. */
    private Double latitude;
    private Double longitude;

    /** 위 사실의 출처. 빈칸으로 나눈 주소 여러 개일 수 있다. API로 내보내지 않는다. */
    @Column(length = 300)
    private String source;

    protected Stadium() {
    }

    public Stadium(String name, String note) {
        this.name = name;
        this.note = note;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getNote() { return note; }
    public Integer getOpenedYear() { return openedYear; }
    public Integer getCapacity() { return capacity; }
    public Roof getRoof() { return roof; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }

    public void setFacts(Integer openedYear, Integer capacity, Roof roof, String source,
            Double latitude, Double longitude) {
        this.openedYear = openedYear;
        this.capacity = capacity;
        this.roof = roof;
        this.source = source;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
