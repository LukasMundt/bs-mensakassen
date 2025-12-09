package de.hawhamburg.mensakassen;

class Semaphore{
    public Semaphore(int startValue){
        counter = startValue;
    }

    public synchronized void Down() throws InterruptedException{
        while(counter <= 0){
            this.wait();
        }
        counter--;
    }

    public synchronized void Up() throws InterruptedException{
        counter++;
        notifyAll();
    }

    private int counter = 0;
}
