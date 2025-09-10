package com.example.escapegame.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private int posX;
    private int posY;

    private Long containsItemId;
    private String requiredItemName;
    private String requiredItemName2;
    private String password;
    private Long targetRoomId;

    @JsonProperty("isDoor")
    private boolean isDoor = false;

    // 연결된 반대편 문 아이디
    private Long connectedDoorId;

    private String imageName;
    private String objectiveHint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    @JsonBackReference
    private Room room;

    public Item(String name, String imageName) {
        this.name = name;
        this.imageName = imageName;
    }

    public Item(String name, String imageName, int posX, int posY, Room room, String description) {
        this.name = name;
        this.imageName = imageName;
        this.posX = posX;
        this.posY = posY;
        this.room = room;
        this.description = description;
    }

    public Item(String name, String imageName, int posX, int posY, Room room, Long targetRoomId) {
        this.name = name;
        this.imageName = imageName;
        this.posX = posX;
        this.posY = posY;
        this.room = room;
        this.targetRoomId = targetRoomId;
        this.isDoor = true;
    }
}
