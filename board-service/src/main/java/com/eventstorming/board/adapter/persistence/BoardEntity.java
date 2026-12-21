package com.eventstorming.board.adapter.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boards")
public class BoardEntity {

    @Id
    private String id;
    private String name;
    private String status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "board_id")
    private List<NoteEntity> notes = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "board_id")
    private List<LinkEntity> links = new ArrayList<>();

    public BoardEntity() {}

    public BoardEntity(String id, String name, String status, List<NoteEntity> notes, List<LinkEntity> links) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.notes = new ArrayList<>(notes);
        this.links = new ArrayList<>(links);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public List<NoteEntity> getNotes() { return notes; }
    public List<LinkEntity> getLinks() { return links; }
}
