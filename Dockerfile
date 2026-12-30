FROM ubuntu

WORKDIR /root/tests

COPY . .

RUN apt-get update -y
RUN apt-get upgrade -y
RUN apt install openjdk-26-jdk -y
RUN apt install git -y
RUN apt install maven -y

ENTRYPOINT ["mvn", "clean", "test"]
