package com.uem.model;

import java.util.List;

public class Order {

    private transient Calculator c1 = new Calculator();
    private String id;
    private List<Article> articles;

    public Order() {
    }

    public Order(String Id, List<Article> listaArticulos) {
        this.id = Id;
        articles = listaArticulos;
    }

    private Calculator getCalc() {
        if (this.c1 == null) {
            this.c1 = new Calculator();
        }
        return this.c1;
    }

    public String getId() {
        return id;
    }

    public void setId(String _id) {
        id = _id;
    }

    public List<Article> getArticulos() {
        return articles;
    }

    public void setArticulos(List<Article> articulos) {
        this.articles = articulos;
    }

    public double getGrossTotal() {
        double total = 0.0;
        if (articles == null) return total;

        for (int i = 0; i < articles.size(); i++) {
            double a = getCalc().multiply(articles.get(i).getCant(), articles.get(i).getPrecio());
            total += a;
        }
        return total;
    }
    
    public double getDiscountedTotal() {
        double total = 0.0;
        if (articles == null) return total;

        for (int i = 0; i < articles.size(); i++) {
            double a = getCalc().discount((getCalc().multiply(articles.get(i).getCant(), articles.get(i).getPrecio())), articles.get(i).getDescuento());
            total += a;
        }
        return total;
    }

    public double getGrossTotalRate(double rate) {
        double total = getGrossTotal();
        total += (rate * total);
        return total;
    }

    public double getDiscountedTotalRate(double rate) {
        double total = getDiscountedTotal();
        total += (rate * total);
        return total;
    }

    public String toString(double euroDolarChange) {
        String texto = "LISTA DE ARTÍCULOS \n\n";
        if (articles == null) return texto;

        for (int i = 0; i < articles.size(); i++) {
            texto += articles.get(i).toString(euroDolarChange) + "\n";
        }
        return texto;
    }
}
