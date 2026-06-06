package com.example.mytv;

import java.util.ArrayList;
import java.util.List;

public class MovieList {

    public static List<Movie> getMovies() {
        List<Movie> movies = new ArrayList<>();

        movies.add(new Movie(
                1,
                "Inception",
                "Warner Bros.",
                "A skilled thief is given a chance at redemption if he can successfully perform inception: planting an idea into someone's subconscious.",
                "https://image.tmdb.org/t/p/w500/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg",
                "https://image.tmdb.org/t/p/w1280/s3TBrRGB1iav7gFOCNx3H31MoES.jpg",
                ""
        ));

        movies.add(new Movie(
                2,
                "Interstellar",
                "Paramount Pictures",
                "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
                "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
                "https://image.tmdb.org/t/p/w1280/pbrkL804c8yAv3zBZR4QPEafpAR.jpg",
                ""
        ));

        movies.add(new Movie(
                3,
                "The Dark Knight",
                "Warner Bros.",
                "Batman faces the Joker, a criminal mastermind who wants to plunge Gotham City into chaos.",
                "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
                "https://image.tmdb.org/t/p/w1280/hqkIcbrOHL86UncnHIsHVcVmzue.jpg",
                ""
        ));

        movies.add(new Movie(
                4,
                "Avatar",
                "20th Century Fox",
                "A paraplegic Marine is sent to the moon Pandora on a unique mission and becomes torn between following orders and protecting an alien civilization.",
                "https://image.tmdb.org/t/p/w500/kyeqWdyUXW608qlYkRqosgbbJyK.jpg",
                "https://image.tmdb.org/t/p/w1280/vL5LR6WdxWPjLPFRLe133jXWsh5.jpg",
                ""
        ));

        movies.add(new Movie(
                5,
                "Avengers: Endgame",
                "Marvel Studios",
                "After the devastating events of Infinity War, the Avengers assemble once more to reverse Thanos' actions and restore balance.",
                "https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg",
                "https://image.tmdb.org/t/p/w1280/7RyHsO4yDXtBv1zUU3mTpHeQ0d5.jpg",
                ""
        ));

        return movies;
    }
}