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

    public void setFacts(Integer openedYear, Integer capacity, Roof roof, String source) {
        this.openedYear = openedYear;
        this.capacity = capacity;
        this.roof = roof;
        this.source = source;
    }
}
