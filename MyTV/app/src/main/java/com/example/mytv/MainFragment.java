package com.example.mytv;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.leanback.app.BackgroundManager;
import androidx.leanback.app.BrowseSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.ListRowPresenter;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;

import com.squareup.picasso.Picasso;

import java.util.List;

public class MainFragment extends BrowseSupportFragment {

    private ArrayObjectAdapter rowsAdapter;
    private BackgroundManager backgroundManager;

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        setupUi();
        setupBackgroundManager();
        loadRows();
        setupEventListeners();
    }

    private void setupUi() {
        setTitle(getString(R.string.browse_title));

        setHeadersState(HEADERS_ENABLED);
        setHeadersTransitionOnBackEnabled(true);

        setBrandColor(Color.rgb(30, 30, 30));
        setSearchAffordanceColor(Color.rgb(255, 152, 0));
    }

    private void setupBackgroundManager() {
        backgroundManager = BackgroundManager.getInstance(requireActivity());
        backgroundManager.attach(requireActivity().getWindow());
    }

    private void loadRows() {
        rowsAdapter = new ArrayObjectAdapter(new ListRowPresenter());

        CardPresenter cardPresenter = new CardPresenter();
        ArrayObjectAdapter movieRowAdapter = new ArrayObjectAdapter(cardPresenter);

        List<Movie> movies = MovieList.getMovies();
        for (Movie movie : movies) {
            movieRowAdapter.add(movie);
        }

        HeaderItem header = new HeaderItem(0, "Favorite Movies");
        rowsAdapter.add(new ListRow(header, movieRowAdapter));

        ArrayObjectAdapter recommendedAdapter = new ArrayObjectAdapter(cardPresenter);
        for (Movie movie : movies) {
            recommendedAdapter.add(movie);
        }

        HeaderItem recommendedHeader = new HeaderItem(1, "Recommended");
        rowsAdapter.add(new ListRow(recommendedHeader, recommendedAdapter));

        setAdapter(rowsAdapter);
    }

    private void setupEventListeners() {
        setOnItemViewClickedListener(new ItemViewClickedListener());

        setOnItemViewSelectedListener((itemViewHolder, item, rowViewHolder, row) -> {
            if (item instanceof Movie) {
                Movie movie = (Movie) item;
                updateBackground(movie.getBackgroundImageUrl());
            }
        });
    }

    private void updateBackground(String imageUrl) {
        Picasso.get()
                .load(imageUrl)
                .resize(1280, 720)
                .centerCrop()
                .into(backgroundManager);
    }

    private final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder,
                                  Object item,
                                  RowPresenter.ViewHolder rowViewHolder,
                                  Row row) {
            if (item instanceof Movie) {
                Movie movie = (Movie) item;
                Intent intent = new Intent(getActivity(), DetailsActivity.class);
                intent.putExtra(DetailsActivity.MOVIE, movie);
                startActivity(intent);
            }
        }
    }
}