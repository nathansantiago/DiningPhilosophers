# Dining Philosophers

*Contributor:* Nathan Santiago

This project solves the Dining Philosophers problem using a semaphore approach.

A semaphore is a counter that controls access to a limited resource (i.e. forks).
- `acquire()` takes a permit (or blocks if none exist)
- `release()` returns a permit

Here, forks are limited resources, and the waiter limits how many philosophers may try to grab forks at the same time.

---

## Design overview

### Philosopher
Each philosopher represents a single thread.

Philosophers implement runnable since they are threads. 
Each philosopher eats and thinks on an infinite loop.

While thinking the thread sleeps for a random amount of time.

To eat the philosopher calls `table.eat(id, philosopherEatingAction)`
The `philosopherEatingAction` is a lambda function that sleeps for a random time to simulate eating.

It is important to note the philosopher does **not** pick up forks directly.

---

### Fork

Each fork has a Semaphore with 1 permit
`pickUp()` calls `semaphore.acquire()`
`putDown()` calls `semaphore.release()`

This means only one philosopher can hold a given fork at any time.

---

### Table
The shared dining table with all forks and the waiter.

Stores the array of forks
Has a waiter semaphore with 4 permits (because there are 5 philosophers). 
This means only 4 philosophers can attempt to pick up forks at once

The table controls eating through the `eat(int id, Runnable philosopherEatingAction)` method
The `eat` method controls the entire eating process allowing for a safe execution.
1. `waiter.acquire()` (asks permission to try eating)
2. pick up left fork
3. pick up right fork
4. run the philosopher's eating action
5. put down both forks
6. `waiter.release()` (leave the table)

The fork and waiter releases happen in a finally statement so they always run.

---

### Spaghetti
Spaghetti is not an object in this implementation.
It is assumed to be unlimited because the important limited resources are forks.

---

## Why this design
### Why the forks are semaphores
A fork is a single shared resource.
Only one philosopher should hold it at a time.
A semaphore with 1 permit models this.

### Why the table controls the eating process
This prevents mistakes like:
1. picking up forks without asking the waiter
2. forgetting to put down a fork
3. releasing the waiter too early

The philosopher only describes behavior (think, eat).
The table enforces safety (waiter + forks).

### Why I used a lambda for eating
Well first off I just wanted to use a lambda for fun because I love functional programming, but it does have its benefits.
The table does not need to know how a philosopher eats.
The philosopher passes a lambda that represents the eating work.
The table runs it only after it has successfully acquired the waiter and both forks.

---

## Preventing deadlock
### What causes deadlock in the classic problem
Deadlock happens when:
- all philosophers pick up one fork
- each waits for the second fork
- nobody can continue

This creates a circular wait.

### What the waiter does
The waiter semaphore allows only 4 philosophers to try to pick up forks at once.

That means at least one philosopher is always forced to wait before taking any fork and someone will eventually be able to get two forks, eat, and release them.

Therefore, using a waiter prevents deadlocks from happening.

---

## Preventing starvation
Starvation means a philosopher keeps waiting and never gets to eat.

This solution helps reduce starvation in two ways:
1. The waiter semaphore is created with fairness enabled making it follow a first-come-first-served allocation pattern.
2. Fork semaphores are also be created with fairness enabled to avoid one philosopher repeatedly cutting in line.

### Is starvation still possible?
Starvation, while rare, can still happen.
Thread scheduling is controlled by the JVM and the OS, and it is not perfectly fair.