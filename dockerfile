FROM openjdk:17-alpine
WORKDIR /app
COPY . /app
RUN javac recipefinder.java
EXPOSE 8081
CMD ["java", "recipefinder"]
