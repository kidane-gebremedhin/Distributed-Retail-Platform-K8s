# Spring Boot Microservices
This repository contains the Distributed Retail Platform with Kubernetes

## Running K8s Cluster
```
cd /k8s/kind
./create-kind-cluster.sh
kubectl apply -f ../manifests/infrastructure
```

## Application Architecture

![img.png](SYSTEM DESIGN.png)
