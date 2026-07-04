package com.pucetec.exam2

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

@SpringBootApplication
class Exam2Application {

    @Bean
    fun init(repo: ParkingSpaceRepository) = CommandLineRunner {
        if (repo.count() == 0L) {
            repo.saveAll((1..5).map { i -> ParkingSpace(spaceCode = "SPACE-$i", status = "AVAILABLE") })
        }
    }
}

fun main(args: Array<String>) {
    runApplication<Exam2Application>(*args)
}