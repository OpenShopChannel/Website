/*
 * Copyright (c) 2021-2026 Open Shop Channel
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with this
 * program. If not, see <https://www.gnu.org/licenses/>.
 */

package org.oscwii.website.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.sentry.okhttp.SentryOkHttpEventListener;
import io.sentry.okhttp.SentryOkHttpInterceptor;
import okhttp3.OkHttpClient;
import org.oscwii.api.OSCAPI;
import org.oscwii.api.impl.APIBackend;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.GitProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@Configuration
public class AppConfig
{
    @Bean
    public Gson gson()
    {
        return new GsonBuilder().create();
    }

    @Bean
    public OkHttpClient httpClient()
    {
        return new OkHttpClient.Builder()
                .addInterceptor(new SentryOkHttpInterceptor())
                .eventListener(new SentryOkHttpEventListener())
                .build();
    }

    @Bean
    public OSCAPI oscAPI(Gson gson, OkHttpClient httpClient, OSCWebConfig config)
    {
        String release = System.getProperty("oscweb.release");
        return new APIBackend(gson, httpClient, config.repoManHost(),
                "OSC Website Server (" + config.baseUrl() + ")/" + release);
    }

    @Autowired
    public void setupSentry(Optional<GitProperties> gitProperties)
    {
        String rel = gitProperties.isEmpty() ? "DEV" : gitProperties.get().getCommitId();
        System.setProperty("oscweb.release", rel);
        System.setProperty("sentry.release", rel);
        System.setProperty("sentry.stacktrace.app.packages", "org.oscwii");
    }
}
