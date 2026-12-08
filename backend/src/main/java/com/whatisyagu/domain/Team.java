package com.whatisyagu.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "team")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 자연 키. 영문 소문자 (kt, samsung …). 밖으로 가리킬 때 쓴다. */
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    /** 원자료가 팀을 가리키는 이름 (KT, 삼성 …). */
    @Column(name = "short_name", nullable = false, unique = true, length = 20)
    private String shortName;

    @Column(name = "full_name", nullable = false, length = 50)
    private String fullName;

    @Column(nullable = false, length = 20)
    private String city;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "stadium_id")
    private Stadium stadium;

    @Column(name = "main_color", nullable = false, length = 50)
    private String mainColor;

    @Column(name = "official_site_url", nullable = false, length = 200)
    private String officialSiteUrl;

    /** 구단 서술(특징). 비어 있으면 화면에서 "준비 중". */
    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "cheer_culture", columnDefinition = "text")
    private String cheerCulture;

    /** 팀 대표 응원가 제목. 아직 안 골랐으면 null (D-092). */
    @Column(name = "cheer_song_title", length = 100)
    private String cheerSongTitle;

    protected Team() {
    }

    public Team(String code, String shortName, String fullName, String city, Stadium stadium,
            String mainColor, String officialSiteUrl) {
        this.code = code;
        this.shortName = shortName;
        this.fullName = fullName;
        this.city = city;
        this.stadium = stadium;
        this.mainColor = mainColor;
        this.officialSiteUrl = officialSiteUrl;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getShortName() { return shortName; }
    public String getFullName() { return fullName; }
    public String getCity() { return city; }
    public Stadium getStadium() { return stadium; }
    public String getMainColor() { return mainColor; }
    public String getOfficialSiteUrl() { return officialSiteUrl; }
    public String getDescription() { return description; }
    public String getCheerCulture() { return cheerCulture; }
    public String getCheerSongTitle() { return cheerSongTitle; }

    public void setCheerSongTitle(String cheerSongTitle) { this.cheerSongTitle = cheerSongTitle; }
}
