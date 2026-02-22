package terreno;

public enum Type {
    PEQUENO(10, 15000),
    MEDIO(15, 30000),
    GRANDE(20, 45000),
    GIGANTE(30, 70000);
    
    private int radius;
    private int price;

    private Type(int radius, int price) {
        this.radius = radius;
        this.price = price;
    }

    public int getRadius() {
        return this.radius;
    }

    public int getPrice() {
        return this.price;
    }
}

