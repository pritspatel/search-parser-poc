package com.example.pgsearch.service;

import ai.djl.inference.Predictor;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.translate.TranslateException;
import com.example.pgsearch.config.EmbeddingProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

@Service
public class EmbeddingService {
    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    private final ZooModel<String, float[]> model;
    private final EmbeddingProperties props;
    private final BlockingQueue<Predictor<String, float[]>> pool;
    private final int poolSize;

    public EmbeddingService(ZooModel<String, float[]> model, EmbeddingProperties props) {
        this.model = model;
        this.props = props;
        this.poolSize = Math.max(2, Runtime.getRuntime().availableProcessors());
        this.pool = new ArrayBlockingQueue<>(poolSize);
    }

    @PostConstruct
    void init() {
        for (int i = 0; i < poolSize; i++) {
            pool.add(model.newPredictor());
        }
        log.info("EmbeddingService ready: model={} dim={} pool={}",
                props.getModelId(), props.getDim(), poolSize);
        // Warm-up
        embed("warm up query");
    }

    @PreDestroy
    void close() {
        for (Predictor<String, float[]> p : pool) {
            p.close();
        }
    }

    public float[] embed(String text) {
        Predictor<String, float[]> p = acquire();
        try {
            return p.predict(text == null ? "" : text);
        } catch (TranslateException e) {
            throw new IllegalStateException("embedding failed", e);
        } finally {
            pool.offer(p);
        }
    }

    public List<float[]> embedBatch(List<String> texts) {
        Predictor<String, float[]> p = acquire();
        try {
            List<String> safe = new ArrayList<>(texts.size());
            for (String t : texts) safe.add(t == null ? "" : t);
            return p.batchPredict(safe);
        } catch (TranslateException e) {
            throw new IllegalStateException("batch embedding failed", e);
        } finally {
            pool.offer(p);
        }
    }

    public int dim() { return props.getDim(); }

    private Predictor<String, float[]> acquire() {
        try {
            Predictor<String, float[]> p = pool.poll(30, TimeUnit.SECONDS);
            if (p == null) throw new IllegalStateException("no predictor available");
            return p;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted acquiring predictor", e);
        }
    }
}
