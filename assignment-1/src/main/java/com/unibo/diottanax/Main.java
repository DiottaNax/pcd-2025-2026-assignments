package com.unibo.diottanax;

public class Main {
    public static void main(String[] args) {
        var astro = new Person("Astro", "Baleno", 24, "Astro");
        var nax = new Person("Federico", "Diotallevi", 24, "Nax");
        nax.greet(astro);
        astro.reply(nax);
    }

    private record Person(String name, String surname, int age, String nickname) {
        public void greet(Person someone) {
            System.out.println("Hi " + call(someone) + ", how are you?");
        }

        public void reply(Person someone) {
            System.out.println("Hi " + call(someone) + "! Everything good, thank you!");
        }

        private String call(Person someone) {
            return ageGap(someone) > 10 ? someone.name() : someone.nickname();
        }

        private int ageGap(Person someone) {
            return someone.age - this.age;
        }
    }
}