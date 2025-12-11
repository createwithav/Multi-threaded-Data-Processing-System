package main

import (
	"fmt"
	"math/rand"
	"sync"
	"time"
)

// Config defines the system parameters
const (
	NumberOfWorkers = 3
	NumberOfTasks   = 10
	QueueCapacity   = 5
)

// Task represents a unit of work
type Task struct {
	ID   int
	Name string
}

// Worker represents a worker that processes tasks
type Worker struct {
	ID int
}

// StartWorker begins the worker's processing loop
func (w *Worker) StartWorker(jobs <-chan Task, results chan<- string, wg *sync.WaitGroup) {
	defer wg.Done()
	fmt.Printf("Worker-%d started.\n", w.ID)

	for task := range jobs {
		fmt.Printf("Worker-%d retrieved task: %s\n", w.ID, task.Name)
		err := w.processTask(task)
		if err != nil {
			fmt.Printf("Worker-%d encountered error: %v\n", w.ID, err)
			results <- fmt.Sprintf("Task %s failed", task.Name)
		} else {
			results <- fmt.Sprintf("Task %s processed by Worker-%d", task.Name, w.ID)
		}
	}
	fmt.Printf("Worker-%d finished execution.\n", w.ID)
}

// processTask simulates computational work
func (w *Worker) processTask(task Task) error {
	// Simulate work
	delay := time.Duration(500+rand.Intn(1000)) * time.Millisecond
	time.Sleep(delay)
	fmt.Printf("Worker-%d processed %s\n", w.ID, task.Name)
	return nil
}

func main() {
	fmt.Println("Starting Data Processing System (Go)")

	// Seed random number generator
	rand.Seed(time.Now().UnixNano())

	// Shared channels
	// jobs is a buffered channel acting as the shared queue
	jobs := make(chan Task, QueueCapacity)
	results := make(chan string, NumberOfTasks)

	var wg sync.WaitGroup

	// Start workers
	for i := 1; i <= NumberOfWorkers; i++ {
		worker := Worker{ID: i}
		wg.Add(1)
		go worker.StartWorker(jobs, results, &wg)
	}

	// Producer: Add tasks to the queue
	go func() {
		for i := 1; i <= NumberOfTasks; i++ {
			task := Task{ID: i, Name: fmt.Sprintf("Task-%d", i)}
			jobs <- task
			fmt.Printf("Main added task: %s\n", task.Name)
			time.Sleep(200 * time.Millisecond) // Simulate task generation time
		}
		close(jobs) // Signal that no more tasks will be sent
		fmt.Println("Main finished adding tasks.")
	}()

	// Wait for all workers to finish
	wg.Wait()
	close(results)

	// Collect results
	fmt.Println("\n--- Results ---")
	for result := range results {
		fmt.Println(result)
	}

	fmt.Println("Data Processing System (Go) completed.")
}
