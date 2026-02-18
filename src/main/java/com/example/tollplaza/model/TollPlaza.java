package com.example.tollplaza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "toll_plaza")
@Getter
@Setter
@NoArgsConstructor
public class TollPlaza {

    /**
     * For simplicity we assume toll plaza name is unique across the dataset.
     * This lets us use JPA's save/saveAll as an efficient upsert operation.
     */
    @Id
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "latitude", nullable = false)
    private double latitude;

    @Column(name = "longitude", nullable = false)
    private double longitude;
}

