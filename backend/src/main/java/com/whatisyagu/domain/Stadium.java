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

    protected Stadium() {
    }

    public Stadium(String name, String note) {
        this.name = name;
        this.note = note;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getNote() { return note; }
}
