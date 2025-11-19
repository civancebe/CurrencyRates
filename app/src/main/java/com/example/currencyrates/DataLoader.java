package com.example.currencyrates;

import android.os.AsyncTask;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class DataLoader extends AsyncTask<String, Void, List<CurrencyRate>> {

    public interface DataLoadedListener {
        void onDataLoaded(List<CurrencyRate> rates);
        void onError(Exception e);
    }

    private DataLoadedListener listener;
    private Exception error;

    public DataLoader(DataLoadedListener listener) {
        this.listener = listener;
    }

    @Override
    protected List<CurrencyRate> doInBackground(String... strings) {
        String urlString = strings[0];
        HttpURLConnection connection = null;
        InputStream inputStream = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(10000); // 10 seconds
            connection.setReadTimeout(10000);    // 10 seconds
            connection.setRequestMethod("GET");
            connection.connect();

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new Exception("HTTP error code: " + responseCode);
            }

            inputStream = connection.getInputStream();
            return Parser.parse(inputStream);

        } catch (Exception e) {
            error = e;
            return null;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception ignored) { }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @Override
    protected void onPostExecute(List<CurrencyRate> currencyRates) {
        if (listener == null) return;

        if (currencyRates != null) {
            listener.onDataLoaded(currencyRates);
        } else {
            listener.onError(error);
        }
    }
}
