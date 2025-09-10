package com.example.escapegame.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 5000)
    private String description;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Item> items = new ArrayList<>();

    private Long northExitToRoomId;
    private Long southExitToRoomId;
    private Long eastExitToRoomId;
    private Long westExitToRoomId;

    private boolean isEndingRoom = false;

    public Room(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
