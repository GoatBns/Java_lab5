# \## Unit Testing and Code Coverage

# 

# The project uses JUnit 5 for unit and integration testing and JaCoCo for code coverage analysis.

# 

# \### Tests

# 

# \- `MessageHistoryTest`: message storage, ordering and encapsulation.

# \- `ThreadPoolTCPServerTest`: server configuration and invalid pool sizes.

# \- `ClientConnectionTest`: TCP communication, welcome messages, echo responses, client disconnection, socket cleanup and atomic counters.

# 

### Code Coverage - JaCoCo

The addition of TCP integration tests increased the overall
instruction coverage from 4% to 25%, with 42% coverage
for the server package.

![JaCoCo Coverage Report](docs/images/jacoco-coverage.png)

*Figure: JaCoCo coverage report after integration testing.*