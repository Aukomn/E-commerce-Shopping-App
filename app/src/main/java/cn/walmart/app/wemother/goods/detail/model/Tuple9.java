package cn.walmart.app.wemother.goods.detail.model;

public class Tuple9<A, B, C, D, E, F, G, H, I> {

    private A first;
    private B second;
    private C third;
    private D fourth;
    private E fifth;
    private F sixth;
    private G seventh;
    private H eighth;
    private I nine;

    public Tuple9(A first, B second, C third, D fourth, E fifth, F sixth, G seventh, H eighth, I nine) {
        this.first = first;
        this.second = second;
        this.third = third;
        this.fourth = fourth;
        this.fifth = fifth;
        this.sixth = sixth;
        this.seventh = seventh;
        this.eighth = eighth;
        this.nine = nine;
    }

    public void setFirst(A first) {
        this.first = first;
    }

    public void setSecond(B second) {
        this.second = second;
    }

    public void setThird(C third) {
        this.third = third;
    }

    public void setFourth(D fourth) {
        this.fourth = fourth;
    }

    public void setFifth(E fifth) {
        this.fifth = fifth;
    }

    public void setSixth(F sixth) {
        this.sixth = sixth;
    }

    public void setSeventh(G seventh) {
        this.seventh = seventh;
    }

    public void setEighth(H eighth) {
        this.eighth = eighth;
    }

    public void setNine(I nine) {
        this.nine = nine;
    }

    public A getFirst() {
        return first;
    }

    public B getSecond() {
        return second;
    }

    public C getThird() {
        return third;
    }

    public D getFourth() {
        return fourth;
    }

    public E getFifth() {
        return fifth;
    }

    public F getSixth() {
        return sixth;
    }

    public G getSeventh() {
        return seventh;
    }

    public H getEighth() {
        return eighth;
    }

    public I getNine() {
        return nine;
    }

}
