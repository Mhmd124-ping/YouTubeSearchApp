package com.example.youtubesearchapp;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.youtubesearchapp.databinding.ActivityMainBinding;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private VideoAdapter adapter;
    private List<VideoItem> videoList;
    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        videoList = new ArrayList<>();
        adapter = new VideoAdapter(videoList);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        binding.btnSearch.setOnClickListener(v -> performSearch());

        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = binding.etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            showMessage("Please enter a search keyword.");
            return;
        }

        if (API_KEY.isEmpty()) {
            showMessage("API Key is missing.");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvMessage.setVisibility(View.GONE);
        videoList.clear();
        adapter.notifyDataSetChanged();

        new Thread(() -> {
            try {
                String encodedQuery = URLEncoder.encode(query, "UTF-8");
                String urlString = "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&q="
                        + encodedQuery + "&maxResults=15&key=" + API_KEY;

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode != 200) {
                    runOnUiThread(() -> {
                        binding.progressBar.setVisibility(View.GONE);
                        if (responseCode == 400 || responseCode == 403) {
                            showMessage("Invalid API Key or quota exceeded.");
                        } else {
                            showMessage("Error: " + responseCode);
                        }
                    });
                    return;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonObject = new JSONObject(response.toString());
                JSONArray items = jsonObject.getJSONArray("items");

                List<VideoItem> tempList = new ArrayList<>();
                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    JSONObject snippet = item.getJSONObject("snippet");

                    String title = snippet.getString("title");
                    String description = snippet.getString("description");
                    String publishTime = snippet.getString("publishedAt");
                    String channelTitle = snippet.getString("channelTitle");
                    String thumbnailUrl = snippet.getJSONObject("thumbnails")
                            .getJSONObject("medium").getString("url");

                    tempList.add(new VideoItem(title, description, publishTime, channelTitle, thumbnailUrl));
                }

                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (tempList.isEmpty()) {
                        showMessage("No results found.");
                    } else {
                        videoList.addAll(tempList);
                        adapter.notifyDataSetChanged();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    showMessage("Network error. Please check your internet connection.");
                });
            }
        }).start();
    }

    private void showMessage(String message) {
        binding.tvMessage.setText(message);
        binding.tvMessage.setVisibility(View.VISIBLE);
    }
}