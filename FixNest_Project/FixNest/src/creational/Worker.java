package creational;

// PATTERN: Factory Method
// Creates different types of workers without exposing creation logic

public abstract class Worker {
    protected String name;
    protected String specialty;
    protected double hourlyRate;

    public Worker(String name) {
        this.name = name;
    }

    public abstract String getServiceDescription();

    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public double getHourlyRate() { return hourlyRate; }

    @Override
    public String toString() {
        return name + " (" + specialty + ") - $" + hourlyRate + "/hr";
    }
}

class Plumber extends Worker {
    public Plumber(String name) {
        super(name);
        this.specialty = "Plumbing";
        this.hourlyRate = 50;
    }
    public String getServiceDescription() { return "Fixes pipes, water leaks, and drainage issues"; }
}

class Electrician extends Worker {
    public Electrician(String name) {
        super(name);
        this.specialty = "Electrical";
        this.hourlyRate = 60;
    }
    public String getServiceDescription() { return "Handles wiring, circuits, and electrical repairs"; }
}

class Carpenter extends Worker {
    public Carpenter(String name) {
        super(name);
        this.specialty = "Carpentry";
        this.hourlyRate = 45;
    }
    public String getServiceDescription() { return "Repairs and builds wooden structures and furniture"; }
}

class ApplianceTechnician extends Worker {
    public ApplianceTechnician(String name) {
        super(name);
        this.specialty = "Appliance Repair";
        this.hourlyRate = 55;
    }
    public String getServiceDescription() { return "Repairs home appliances (AC, fridge, washer)"; }
}

class Painter extends Worker {
    public Painter(String name) {
        super(name);
        this.specialty = "Painting";
        this.hourlyRate = 40;
    }
    public String getServiceDescription() { return "Paints walls, ceilings, and surfaces"; }
}

class Cleaner extends Worker {
    public Cleaner(String name) {
        super(name);
        this.specialty = "Cleaning";
        this.hourlyRate = 35;
    }
    public String getServiceDescription() { return "Deep cleaning and housekeeping services"; }
}
