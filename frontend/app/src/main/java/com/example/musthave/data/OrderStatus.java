package com.example.musthave.data;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class OrderStatus {

    private static final String[] TITLES = {"Pedido confirmado", "Em separação", "Pedido enviado", "Pedido entregue"};
    private static final String[] SHORT = {"Confirmado", "Separando", "Enviado", "Entregue"};
    private static final long[] STEP_START_MIN = {0, 1, 5, 30};
    private static final int DELIVERY_DAYS = 3;

    public final int step;
    public final Date createdAt;

    private OrderStatus(int step, Date createdAt) {
        this.step = step;
        this.createdAt = createdAt;
    }

    public static OrderStatus of(String createdAt) {
        Date date = parse(createdAt);
        if (date == null) {
            return new OrderStatus(0, null);
        }
        long minutes = (System.currentTimeMillis() - date.getTime()) / 60000;
        int step = 0;
        for (int i = 0; i < STEP_START_MIN.length; i++) {
            if (minutes >= STEP_START_MIN[i]) {
                step = i;
            }
        }
        return new OrderStatus(step, date);
    }

    public int totalSteps() {
        return TITLES.length;
    }

    public String title() {
        return TITLES[step];
    }

    public String shortLabel() {
        return SHORT[step];
    }

    public float progress() {
        return (step + 1f) / TITLES.length;
    }

    public boolean canCancel() {
        return step < 2;
    }

    public boolean isDelivered() {
        return step == TITLES.length - 1;
    }

    public String description() {
        if (createdAt == null) {
            return "Acompanhe seu pedido por aqui.";
        }
        if (isDelivered()) {
            return "Seu pedido foi entregue. Aproveite!";
        }
        Date delivery = new Date(createdAt.getTime() + DELIVERY_DAYS * 24L * 60 * 60 * 1000);
        return "Seu pedido será entregue até " + format(delivery, "dd 'de' MMMM");
    }

    public String history() {
        String text = "Etapa " + (step + 1) + " de " + TITLES.length;
        return isDelivered() ? text : text + " · Próxima: " + TITLES[step + 1];
    }

    public String createdAtText() {
        return createdAt == null ? "" : format(createdAt, "dd/MM/yyyy 'às' HH:mm");
    }

    private static String format(Date date, String pattern) {
        return new SimpleDateFormat(pattern, Locale.forLanguageTag("pt-BR")).format(date);
    }

    private static Date parse(String text) {
        if (text == null || text.length() < 19) {
            return null;
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(text.substring(0, 19));
        } catch (ParseException e) {
            return null;
        }
    }
}
