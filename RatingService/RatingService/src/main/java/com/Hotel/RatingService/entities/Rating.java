package com.Hotel.RatingService.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name="user_ratings")
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private int ratingId;

    @Column
    private String userId;

    @Column
    private String hotelId;

    @Column
    private int rating;

    @Column
    private String feedback;
}
