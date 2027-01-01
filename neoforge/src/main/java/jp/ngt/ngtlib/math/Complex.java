package jp.ngt.ngtlib.math;

/** 複素数 (1.12.2) */
public final class Complex {
    private final double real, imaginary;

    public Complex(double r, double i) {
        this.real = r;
        this.imaginary = i;
    }

    public Complex add(Complex c) {
        return new Complex(this.real + c.real, this.imaginary + c.imaginary);
    }

    public Complex multiply(Complex c) {
        return new Complex(this.real * c.real - this.imaginary * c.imaginary, this.real * c.imaginary + this.imaginary * c.real);
    }

    public double absSq() {
        return this.real * this.real + this.imaginary * this.imaginary;
    }
}
