# Kubernetes learning checklist

Every page under [Concepts](https://kubernetes.io/docs/concepts/) and [Tasks](https://kubernetes.io/docs/tasks/), taken from the site navigation and sitemap (docs shown as v1.37, matching our cluster).

## How to use

Tick a box only after you have **done the exercise and can explain it**.

| Mode | Meaning |
|---|---|
| ExpressPay | Practise on our project |
| Lab | Use a temporary cluster (`kind create cluster --name lab`) |
| Read | Not practical on this Mac, or does not apply: read and summarise |

**Started** means we have used it, but not studied it fully.

Key pages have their own exercise. Other pages share the section exercise, shown under each heading; refine it when you reach the page.

---

# Concepts

## Overview

Section exercise: Inspect our objects; add namespaces, labels and annotations

- [ ] [Overview](https://kubernetes.io/docs/concepts/overview/) · ExpressPay
  - [ ] [Kubernetes Components](https://kubernetes.io/docs/concepts/overview/components/) · ExpressPay · List kube-system Pods and name each job · **Started**
  - [ ] [Objects In Kubernetes](https://kubernetes.io/docs/concepts/overview/working-with-objects/) · ExpressPay
    - [ ] [Kubernetes Object Management](https://kubernetes.io/docs/concepts/overview/working-with-objects/object-management/) · ExpressPay
    - [ ] [Object Names and IDs](https://kubernetes.io/docs/concepts/overview/working-with-objects/names/) · ExpressPay
    - [ ] [Labels and Selectors](https://kubernetes.io/docs/concepts/overview/working-with-objects/labels/) · ExpressPay · Select Pods with `kubectl get pods -l app=merchant-service`
    - [ ] [Namespaces](https://kubernetes.io/docs/concepts/overview/working-with-objects/namespaces/) · ExpressPay · Move ExpressPay into an `expresspay` namespace
    - [ ] [Annotations](https://kubernetes.io/docs/concepts/overview/working-with-objects/annotations/) · ExpressPay
    - [ ] [Field Selectors](https://kubernetes.io/docs/concepts/overview/working-with-objects/field-selectors/) · ExpressPay
    - [ ] [Finalizers](https://kubernetes.io/docs/concepts/overview/working-with-objects/finalizers/) · ExpressPay
    - [ ] [Owners and Dependents](https://kubernetes.io/docs/concepts/overview/working-with-objects/owners-dependents/) · ExpressPay
    - [ ] [Recommended Labels](https://kubernetes.io/docs/concepts/overview/working-with-objects/common-labels/) · ExpressPay
    - [ ] [Storage Versions](https://kubernetes.io/docs/concepts/overview/working-with-objects/storage-version/) · ExpressPay
  - [ ] [The Kubernetes API](https://kubernetes.io/docs/concepts/overview/kubernetes-api/) · ExpressPay
  - [ ] [The kubectl command-line tool](https://kubernetes.io/docs/concepts/overview/kubectl/) · ExpressPay

## Cluster Architecture

Section exercise: Inspect and break parts of the kind cluster; watch it recover

- [ ] [Cluster Architecture](https://kubernetes.io/docs/concepts/architecture/) · ExpressPay
  - [ ] [Nodes](https://kubernetes.io/docs/concepts/architecture/nodes/) · ExpressPay · Describe a node; stop a worker and watch Pods
  - [ ] [Communication between Nodes and the Control Plane](https://kubernetes.io/docs/concepts/architecture/control-plane-node-communication/) · ExpressPay
  - [ ] [Controllers](https://kubernetes.io/docs/concepts/architecture/controller/) · ExpressPay
  - [ ] [Leases](https://kubernetes.io/docs/concepts/architecture/leases/) · ExpressPay
  - [ ] [Cloud Controller Manager](https://kubernetes.io/docs/concepts/architecture/cloud-controller/) · Read
  - [ ] [About cgroup v2](https://kubernetes.io/docs/concepts/architecture/cgroups/) · ExpressPay
  - [ ] [Kubernetes Self-Healing](https://kubernetes.io/docs/concepts/architecture/self-healing/) · ExpressPay · Delete a Pod and watch the replacement · **Started**
  - [ ] [Garbage Collection](https://kubernetes.io/docs/concepts/architecture/garbage-collection/) · ExpressPay
  - [ ] [Mixed Version Proxy](https://kubernetes.io/docs/concepts/architecture/mixed-version-proxy/) · ExpressPay

## Containers

Section exercise: Work with our service images

- [ ] [Containers](https://kubernetes.io/docs/concepts/containers/) · ExpressPay
  - [ ] [Images](https://kubernetes.io/docs/concepts/containers/images/) · ExpressPay · Build, tag `0.2`, load into kind · **Started**
  - [ ] [Container Environment](https://kubernetes.io/docs/concepts/containers/container-environment/) · ExpressPay
  - [ ] [Runtime Class](https://kubernetes.io/docs/concepts/containers/runtime-class/) · ExpressPay
  - [ ] [Container Lifecycle Hooks](https://kubernetes.io/docs/concepts/containers/container-lifecycle-hooks/) · ExpressPay · Add a `preStop` hook
  - [ ] [Container Runtime Interface (CRI)](https://kubernetes.io/docs/concepts/containers/cri/) · ExpressPay

## Workloads

Section exercise: Run ExpressPay services in different workload types

- [ ] [Workloads](https://kubernetes.io/docs/concepts/workloads/) · ExpressPay
  - [ ] [Pods](https://kubernetes.io/docs/concepts/workloads/pods/) · ExpressPay · **Started**
    - [ ] [Pod Lifecycle](https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle/) · ExpressPay · Watch Pending, Running, CrashLoopBackOff
    - [ ] [Pod Conditions](https://kubernetes.io/docs/concepts/workloads/pods/pod-condition/) · ExpressPay
    - [ ] [Init Containers](https://kubernetes.io/docs/concepts/workloads/pods/init-containers/) · ExpressPay · Wait for MySQL before the app starts
    - [ ] [Termination of Pods](https://kubernetes.io/docs/concepts/workloads/pods/pod-termination/) · ExpressPay
    - [ ] [Sidecar Containers](https://kubernetes.io/docs/concepts/workloads/pods/sidecar-containers/) · ExpressPay · Add a log sidecar
    - [ ] [Ephemeral Containers](https://kubernetes.io/docs/concepts/workloads/pods/ephemeral-containers/) · ExpressPay
    - [ ] [Liveness, Readiness, and Startup Probes](https://kubernetes.io/docs/concepts/workloads/pods/probes/) · ExpressPay · Break readiness by stopping MySQL · **Started**
    - [ ] [Disruptions](https://kubernetes.io/docs/concepts/workloads/pods/disruptions/) · ExpressPay · Protect services with a PodDisruptionBudget
    - [ ] [Pod Hostname](https://kubernetes.io/docs/concepts/workloads/pods/pod-hostname/) · ExpressPay
    - [ ] [Pod Quality of Service Classes](https://kubernetes.io/docs/concepts/workloads/pods/pod-qos/) · ExpressPay · Compare QoS classes by changing requests and limits
    - [ ] [Scheduling Group](https://kubernetes.io/docs/concepts/workloads/pods/scheduling-group/) · ExpressPay
    - [ ] [Static Pods](https://kubernetes.io/docs/concepts/workloads/pods/static-pods/) · ExpressPay
    - [ ] [User Namespaces](https://kubernetes.io/docs/concepts/workloads/pods/user-namespaces/) · ExpressPay
    - [ ] [Downward API](https://kubernetes.io/docs/concepts/workloads/pods/downward-api/) · ExpressPay
    - [ ] [Advanced Pod Configuration](https://kubernetes.io/docs/concepts/workloads/pods/advanced-pod-config/) · ExpressPay
  - [ ] [Workload Management](https://kubernetes.io/docs/concepts/workloads/controllers/) · ExpressPay
    - [ ] [Deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/) · ExpressPay · Roll out and roll back merchant-service · **Started**
    - [ ] [ReplicaSet](https://kubernetes.io/docs/concepts/workloads/controllers/replicaset/) · ExpressPay · Inspect the ReplicaSets behind a rollout
    - [ ] [StatefulSets](https://kubernetes.io/docs/concepts/workloads/controllers/statefulset/) · ExpressPay · Run MySQL as a StatefulSet
    - [ ] [DaemonSet](https://kubernetes.io/docs/concepts/workloads/controllers/daemonset/) · ExpressPay · Run a log collector on every node
    - [ ] [Jobs](https://kubernetes.io/docs/concepts/workloads/controllers/job/) · ExpressPay · Run a one-time database task
    - [ ] [Automatic Cleanup for Finished Jobs](https://kubernetes.io/docs/concepts/workloads/controllers/ttlafterfinished/) · ExpressPay
    - [ ] [CronJob](https://kubernetes.io/docs/concepts/workloads/controllers/cron-jobs/) · ExpressPay · Expire old pending payments
    - [ ] [ReplicationController](https://kubernetes.io/docs/concepts/workloads/controllers/replicationcontroller/) · ExpressPay
  - [ ] [Managing Workloads](https://kubernetes.io/docs/concepts/workloads/management/) · ExpressPay
  - [ ] [Autoscaling Workloads](https://kubernetes.io/docs/concepts/workloads/autoscaling/) · ExpressPay
    - [ ] [Horizontal Pod Autoscaling](https://kubernetes.io/docs/concepts/workloads/autoscaling/horizontal-pod-autoscale/) · ExpressPay · Autoscale order-service under k6 load
    - [ ] [Vertical Pod Autoscaling](https://kubernetes.io/docs/concepts/workloads/autoscaling/vertical-pod-autoscale/) · ExpressPay
  - [ ] [Workload API](https://kubernetes.io/docs/concepts/workloads/workload-api/) · Lab
    - [ ] [Pod Group Disruption and Priority](https://kubernetes.io/docs/concepts/workloads/workload-api/disruption-and-priority/) · Lab
    - [ ] [PodGroup Scheduling Policies](https://kubernetes.io/docs/concepts/workloads/workload-api/policies/) · Lab
    - [ ] [Topology-Aware Workload Scheduling](https://kubernetes.io/docs/concepts/workloads/workload-api/topology-aware-scheduling/) · Lab
    - [ ] [Scheduling Building Block APIs and the workloadbuilder Library](https://kubernetes.io/docs/concepts/workloads/workload-api/workloadbuilder/) · Lab
  - [ ] [PodGroup API](https://kubernetes.io/docs/concepts/workloads/podgroup-api/) · Lab
    - [ ] [PodGroup Lifecycle](https://kubernetes.io/docs/concepts/workloads/podgroup-api/lifecycle/) · Lab
  - [ ] [CompositePodGroup API](https://kubernetes.io/docs/concepts/workloads/compositepodgroup-api/) · Lab
    - [ ] [CompositePodGroup Lifecycle](https://kubernetes.io/docs/concepts/workloads/compositepodgroup-api/lifecycle/) · Lab

## Services, Load Balancing, and Networking

Section exercise: Connect and expose ExpressPay services

- [ ] [Services, Load Balancing, and Networking](https://kubernetes.io/docs/concepts/services-networking/) · ExpressPay
  - [ ] [Service](https://kubernetes.io/docs/concepts/services-networking/service/) · ExpressPay · Compare ClusterIP and NodePort · **Started**
  - [ ] [Ingress](https://kubernetes.io/docs/concepts/services-networking/ingress/) · ExpressPay · Route paths to services
  - [ ] [Ingress Controllers](https://kubernetes.io/docs/concepts/services-networking/ingress-controllers/) · ExpressPay
  - [ ] [Gateway API](https://kubernetes.io/docs/concepts/services-networking/gateway/) · ExpressPay · Expose services through a Gateway
  - [ ] [EndpointSlices](https://kubernetes.io/docs/concepts/services-networking/endpoint-slices/) · ExpressPay · Watch endpoints change as Pods become ready
  - [ ] [Network Policies](https://kubernetes.io/docs/concepts/services-networking/network-policies/) · ExpressPay · Allow only intended traffic between services
  - [ ] [DNS for Services and Pods](https://kubernetes.io/docs/concepts/services-networking/dns-pod-service/) · ExpressPay · Resolve a Service name from inside a Pod
  - [ ] [IPv4/IPv6 dual-stack](https://kubernetes.io/docs/concepts/services-networking/dual-stack/) · Lab
  - [ ] [Topology Aware Routing](https://kubernetes.io/docs/concepts/services-networking/topology-aware-routing/) · Lab
  - [ ] [Networking on Windows](https://kubernetes.io/docs/concepts/services-networking/windows-networking/) · Read
  - [ ] [Service ClusterIP allocation](https://kubernetes.io/docs/concepts/services-networking/cluster-ip-allocation/) · ExpressPay
  - [ ] [Service Internal Traffic Policy](https://kubernetes.io/docs/concepts/services-networking/service-traffic-policy/) · ExpressPay

## Storage

Section exercise: Give MySQL and KMS persistent storage

- [ ] [Storage](https://kubernetes.io/docs/concepts/storage/) · ExpressPay
  - [ ] [Volumes](https://kubernetes.io/docs/concepts/storage/volumes/) · ExpressPay · Mount an emptyDir and a ConfigMap
  - [ ] [Persistent Volumes](https://kubernetes.io/docs/concepts/storage/persistent-volumes/) · ExpressPay · Keep MySQL data across Pod deletion
  - [ ] [Projected Volumes](https://kubernetes.io/docs/concepts/storage/projected-volumes/) · ExpressPay
  - [ ] [Ephemeral Volumes](https://kubernetes.io/docs/concepts/storage/ephemeral-volumes/) · ExpressPay
  - [ ] [Storage Classes](https://kubernetes.io/docs/concepts/storage/storage-classes/) · ExpressPay · Inspect the kind StorageClass
  - [ ] [Volume Attributes Classes](https://kubernetes.io/docs/concepts/storage/volume-attributes-classes/) · ExpressPay
  - [ ] [Dynamic Volume Provisioning](https://kubernetes.io/docs/concepts/storage/dynamic-provisioning/) · ExpressPay
  - [ ] [Volume Snapshots](https://kubernetes.io/docs/concepts/storage/volume-snapshots/) · ExpressPay
  - [ ] [Volume Snapshot Classes](https://kubernetes.io/docs/concepts/storage/volume-snapshot-classes/) · ExpressPay
  - [ ] [CSI Volume Cloning](https://kubernetes.io/docs/concepts/storage/volume-pvc-datasource/) · ExpressPay
  - [ ] [Volume Populators and Data Sources](https://kubernetes.io/docs/concepts/storage/volume-populators-and-data-sources/) · ExpressPay
  - [ ] [Storage Capacity](https://kubernetes.io/docs/concepts/storage/storage-capacity/) · ExpressPay
  - [ ] [Node-specific Volume Limits](https://kubernetes.io/docs/concepts/storage/storage-limits/) · ExpressPay
  - [ ] [Local ephemeral storage](https://kubernetes.io/docs/concepts/storage/ephemeral-storage/) · ExpressPay
  - [ ] [Volume Health Monitoring](https://kubernetes.io/docs/concepts/storage/volume-health-monitoring/) · ExpressPay
  - [ ] [Windows Storage](https://kubernetes.io/docs/concepts/storage/windows-storage/) · Read

## Configuration

Section exercise: Configure ExpressPay services

- [ ] [Configuration](https://kubernetes.io/docs/concepts/configuration/) · ExpressPay
  - [ ] [ConfigMaps](https://kubernetes.io/docs/concepts/configuration/configmap/) · ExpressPay · Settings for each service · **Started**
  - [ ] [Secrets](https://kubernetes.io/docs/concepts/configuration/secret/) · ExpressPay · Database and admin passwords · **Started**
  - [ ] [Resource Management for Pods and Containers](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/) · ExpressPay · Set requests and limits; trigger an OOM kill · **Started**
  - [ ] [Organizing Cluster Access Using kubeconfig Files](https://kubernetes.io/docs/concepts/configuration/organize-cluster-access-kubeconfig/) · ExpressPay
  - [ ] [Resource Management for Windows nodes](https://kubernetes.io/docs/concepts/configuration/windows-resource-management/) · Read

## Security

Section exercise: Lock down the ExpressPay namespace

- [ ] [Security](https://kubernetes.io/docs/concepts/security/) · ExpressPay
  - [ ] [Cloud Native Security](https://kubernetes.io/docs/concepts/security/cloud-native-security/) · ExpressPay
  - [ ] [Pod Security Standards](https://kubernetes.io/docs/concepts/security/pod-security-standards/) · ExpressPay · Enforce the restricted profile
  - [ ] [Pod Security Admission](https://kubernetes.io/docs/concepts/security/pod-security-admission/) · ExpressPay
  - [ ] [Service Accounts](https://kubernetes.io/docs/concepts/security/service-accounts/) · ExpressPay · Give each service its own ServiceAccount
  - [ ] [Pod Security Policies](https://kubernetes.io/docs/concepts/security/pod-security-policy/) · Read
  - [ ] [Security For Linux Nodes](https://kubernetes.io/docs/concepts/security/linux-security/) · ExpressPay
  - [ ] [Security For Windows Nodes](https://kubernetes.io/docs/concepts/security/windows-security/) · Read
  - [ ] [Controlling Access to the Kubernetes API](https://kubernetes.io/docs/concepts/security/controlling-access/) · ExpressPay
  - [ ] [Role Based Access Control Good Practices](https://kubernetes.io/docs/concepts/security/rbac-good-practices/) · ExpressPay
  - [ ] [Good practices for Kubernetes Secrets](https://kubernetes.io/docs/concepts/security/secrets-good-practices/) · ExpressPay
  - [ ] [Multi-tenancy](https://kubernetes.io/docs/concepts/security/multi-tenancy/) · ExpressPay
    - [ ] [Hardening Guide - Authentication Mechanisms](https://kubernetes.io/docs/concepts/security/hardening-guide/authentication-mechanisms/) · ExpressPay
    - [ ] [Hardening Guide - Dynamic Resource Allocation](https://kubernetes.io/docs/concepts/security/hardening-guide/dynamic-resource-allocation/) · Lab
    - [ ] [Hardening Guide - Scheduler Configuration](https://kubernetes.io/docs/concepts/security/hardening-guide/scheduler/) · ExpressPay
  - [ ] [Kubernetes API Server Bypass Risks](https://kubernetes.io/docs/concepts/security/api-server-bypass-risks/) · ExpressPay
  - [ ] [Linux kernel security constraints for Pods and containers](https://kubernetes.io/docs/concepts/security/linux-kernel-security-constraints/) · ExpressPay
  - [ ] [Security Checklist](https://kubernetes.io/docs/concepts/security/security-checklist/) · ExpressPay
  - [ ] [Application Security Checklist](https://kubernetes.io/docs/concepts/security/application-security-checklist/) · ExpressPay

## Policies

Section exercise: Limit what the namespace may use

- [ ] [Policies](https://kubernetes.io/docs/concepts/policy/) · ExpressPay
  - [ ] [Limit Ranges](https://kubernetes.io/docs/concepts/policy/limit-range/) · ExpressPay · Set default requests and limits
  - [ ] [Resource Quotas](https://kubernetes.io/docs/concepts/policy/resource-quotas/) · ExpressPay · Cap the namespace
  - [ ] [Process ID Limits And Reservations](https://kubernetes.io/docs/concepts/policy/pid-limiting/) · ExpressPay

## Scheduling, Preemption and Eviction

Section exercise: Control where ExpressPay Pods run

- [ ] [Scheduling, Preemption and Eviction](https://kubernetes.io/docs/concepts/scheduling-eviction/) · ExpressPay
  - [ ] [Kubernetes Scheduler](https://kubernetes.io/docs/concepts/scheduling-eviction/kube-scheduler/) · ExpressPay
  - [ ] [Running multiple schedulers](https://kubernetes.io/docs/concepts/scheduling-eviction/running-multiple-schedulers/) · Lab
  - [ ] [Assigning Pods to Nodes](https://kubernetes.io/docs/concepts/scheduling-eviction/assign-pod-node/) · ExpressPay · Place Pods with affinity rules
  - [ ] [Pod Overhead](https://kubernetes.io/docs/concepts/scheduling-eviction/pod-overhead/) · ExpressPay
  - [ ] [Pod Scheduling Readiness](https://kubernetes.io/docs/concepts/scheduling-eviction/pod-scheduling-readiness/) · ExpressPay
  - [ ] [Pod Topology Spread Constraints](https://kubernetes.io/docs/concepts/scheduling-eviction/topology-spread-constraints/) · ExpressPay · Spread replicas across workers
  - [ ] [Taints and Tolerations](https://kubernetes.io/docs/concepts/scheduling-eviction/taint-and-toleration/) · ExpressPay · Reserve a worker for the database
  - [ ] [Scheduling Framework](https://kubernetes.io/docs/concepts/scheduling-eviction/scheduling-framework/) · ExpressPay
  - [ ] [Gang Scheduling](https://kubernetes.io/docs/concepts/scheduling-eviction/gang-scheduling/) · Lab
  - [ ] [Scheduler Performance Tuning](https://kubernetes.io/docs/concepts/scheduling-eviction/scheduler-perf-tuning/) · ExpressPay
  - [ ] [PodGroup Scheduling](https://kubernetes.io/docs/concepts/scheduling-eviction/podgroup-scheduling/) · Lab
  - [ ] [Resource Bin Packing](https://kubernetes.io/docs/concepts/scheduling-eviction/resource-bin-packing/) · ExpressPay
  - [ ] [Workload-Aware Preemption](https://kubernetes.io/docs/concepts/scheduling-eviction/workload-aware-preemption/) · ExpressPay
  - [ ] [Topology-Aware Workload Scheduling](https://kubernetes.io/docs/concepts/scheduling-eviction/topology-aware-scheduling/) · Lab
  - [ ] [Pod Priority and Preemption](https://kubernetes.io/docs/concepts/scheduling-eviction/pod-priority-preemption/) · ExpressPay
  - [ ] [Node-pressure Eviction](https://kubernetes.io/docs/concepts/scheduling-eviction/node-pressure-eviction/) · ExpressPay · Read, then observe on a lab cluster
  - [ ] [API-initiated Eviction](https://kubernetes.io/docs/concepts/scheduling-eviction/api-eviction/) · ExpressPay
  - [ ] [Node Declared Features](https://kubernetes.io/docs/concepts/scheduling-eviction/node-declared-features/) · ExpressPay

## Resource Management

Section exercise: Set and observe resources for services

- [ ] [Resource Management](https://kubernetes.io/docs/concepts/resource-management/) · ExpressPay
  - [ ] [Effective Pod requests and limits](https://kubernetes.io/docs/concepts/resource-management/effective-pod-requests-limits/) · ExpressPay
  - [ ] [Resource managers](https://kubernetes.io/docs/concepts/resource-management/resource-managers/) · ExpressPay
  - [ ] [Dynamic Resource Allocation](https://kubernetes.io/docs/concepts/resource-management/dynamic-resource-allocation/) · Lab
    - [ ] [DRA API Objects](https://kubernetes.io/docs/concepts/resource-management/dynamic-resource-allocation/dra-api/) · Lab
    - [ ] [How DRA Works](https://kubernetes.io/docs/concepts/resource-management/dynamic-resource-allocation/how-dra-works/) · Lab
    - [ ] [Observability of Dynamic Resources](https://kubernetes.io/docs/concepts/resource-management/dynamic-resource-allocation/dra-observability/) · Lab
    - [ ] [DRA Features](https://kubernetes.io/docs/concepts/resource-management/dynamic-resource-allocation/dra-features/) · Lab
    - [ ] [Device Taints and Tolerations](https://kubernetes.io/docs/concepts/resource-management/dynamic-resource-allocation/device-taints/) · Lab
  - [ ] [Pod-level resource managers](https://kubernetes.io/docs/concepts/resource-management/pod-level-resource-managers/) · ExpressPay

## Cluster Administration

Section exercise: Operate and observe the cluster

- [ ] [Cluster Administration](https://kubernetes.io/docs/concepts/cluster-administration/) · ExpressPay
  - [ ] [Node Shutdowns](https://kubernetes.io/docs/concepts/cluster-administration/node-shutdown/) · ExpressPay
  - [ ] [Swap memory management](https://kubernetes.io/docs/concepts/cluster-administration/swap-memory-management/) · Lab
  - [ ] [Node Autoscaling](https://kubernetes.io/docs/concepts/cluster-administration/node-autoscaling/) · Read
  - [ ] [Certificates](https://kubernetes.io/docs/concepts/cluster-administration/certificates/) · Lab
  - [ ] [Cluster Networking](https://kubernetes.io/docs/concepts/cluster-administration/networking/) · ExpressPay
  - [ ] [Observability](https://kubernetes.io/docs/concepts/cluster-administration/observability/) · ExpressPay
  - [ ] [Admission Webhook Good Practices](https://kubernetes.io/docs/concepts/cluster-administration/admission-webhooks-good-practices/) · ExpressPay
  - [ ] [Good practices for Dynamic Resource Allocation as a Cluster Admin](https://kubernetes.io/docs/concepts/cluster-administration/dra/) · Lab
  - [ ] [Logging Architecture](https://kubernetes.io/docs/concepts/cluster-administration/logging/) · ExpressPay · Follow request logs from several Pods
  - [ ] [Compatibility Version For Kubernetes Control Plane Components](https://kubernetes.io/docs/concepts/cluster-administration/compatibility-version/) · ExpressPay
  - [ ] [Metrics For Kubernetes System Components](https://kubernetes.io/docs/concepts/cluster-administration/system-metrics/) · ExpressPay
  - [ ] [Metrics for Kubernetes Object States](https://kubernetes.io/docs/concepts/cluster-administration/kube-state-metrics/) · ExpressPay
  - [ ] [System Logs](https://kubernetes.io/docs/concepts/cluster-administration/system-logs/) · ExpressPay
  - [ ] [Traces For Kubernetes System Components](https://kubernetes.io/docs/concepts/cluster-administration/system-traces/) · ExpressPay
  - [ ] [Proxies in Kubernetes](https://kubernetes.io/docs/concepts/cluster-administration/proxies/) · ExpressPay
  - [ ] [API Priority and Fairness](https://kubernetes.io/docs/concepts/cluster-administration/flow-control/) · ExpressPay
  - [ ] [Installing Addons](https://kubernetes.io/docs/concepts/cluster-administration/addons/) · ExpressPay
  - [ ] [Coordinated Leader Election](https://kubernetes.io/docs/concepts/cluster-administration/coordinated-leader-election/) · ExpressPay

## Windows in Kubernetes

Section exercise: Read only: needs Windows nodes

- [ ] [Windows in Kubernetes](https://kubernetes.io/docs/concepts/windows/) · Read
  - [ ] [Windows containers in Kubernetes](https://kubernetes.io/docs/concepts/windows/intro/) · Read
  - [ ] [Guide for Running Windows Containers in Kubernetes](https://kubernetes.io/docs/concepts/windows/user-guide/) · Read

## Extending Kubernetes

Section exercise: Build a custom resource and operator

- [ ] [Extending Kubernetes](https://kubernetes.io/docs/concepts/extend-kubernetes/) · Lab
  - [ ] [Compute, Storage, and Networking Extensions](https://kubernetes.io/docs/concepts/extend-kubernetes/compute-storage-net/) · Lab
    - [ ] [Network Plugins](https://kubernetes.io/docs/concepts/extend-kubernetes/compute-storage-net/network-plugins/) · Lab
    - [ ] [Device Plugins](https://kubernetes.io/docs/concepts/extend-kubernetes/compute-storage-net/device-plugins/) · Lab
  - [ ] [Extending the Kubernetes API](https://kubernetes.io/docs/concepts/extend-kubernetes/api-extension/) · Lab
    - [ ] [Custom Resources](https://kubernetes.io/docs/concepts/extend-kubernetes/api-extension/custom-resources/) · Lab · Define a `Merchant` custom resource
    - [ ] [Kubernetes API Aggregation Layer](https://kubernetes.io/docs/concepts/extend-kubernetes/api-extension/apiserver-aggregation/) · Lab
  - [ ] [Operator pattern](https://kubernetes.io/docs/concepts/extend-kubernetes/operator/) · Lab · Write or install an operator

---

# Tasks

## Install Tools

Section exercise: Install and verify the tool

- [ ] [Install Tools](https://kubernetes.io/docs/tasks/tools/) · ExpressPay
  - [ ] [Install and Set Up kubectl on Linux](https://kubernetes.io/docs/tasks/tools/install-kubectl-linux/) · Read
  - [ ] [Install and Set Up kubectl on macOS](https://kubernetes.io/docs/tasks/tools/install-kubectl-macos/) · ExpressPay · **Started**
  - [ ] [Install and Set Up kubectl on Windows](https://kubernetes.io/docs/tasks/tools/install-kubectl-windows/) · Read

## Administer a Cluster

Section exercise: Practise on a lab cluster

- [ ] [Administer a Cluster](https://kubernetes.io/docs/tasks/administer-cluster/) · Lab
  - [ ] [Administration with kubeadm](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/) · Lab
    - [ ] [Adding Linux worker nodes](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/adding-linux-nodes/) · Lab
    - [ ] [Adding Windows worker nodes](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/adding-windows-nodes/) · Read
    - [ ] [Upgrading kubeadm clusters](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/kubeadm-upgrade/) · Lab
    - [ ] [Upgrading Linux nodes](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/upgrading-linux-nodes/) · Lab
    - [ ] [Upgrading Windows nodes](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/upgrading-windows-nodes/) · Read
    - [ ] [Certificate Management with kubeadm](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/kubeadm-certs/) · Lab
    - [ ] [Reconfiguring a kubeadm cluster](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/kubeadm-reconfigure/) · Lab
    - [ ] [Changing The Kubernetes Package Repository](https://kubernetes.io/docs/tasks/administer-cluster/kubeadm/change-package-repository/) · Lab
  - [ ] [Overprovision Node Capacity For A Cluster](https://kubernetes.io/docs/tasks/administer-cluster/node-overprovisioning/) · Lab
  - [ ] [Migrating from dockershim](https://kubernetes.io/docs/tasks/administer-cluster/migrating-from-dockershim/) · Read
    - [ ] [Changing the Container Runtime on a Node from Docker Engine to containerd](https://kubernetes.io/docs/tasks/administer-cluster/migrating-from-dockershim/change-runtime-containerd/) · Read
    - [ ] [Find Out What Container Runtime is Used on a Node](https://kubernetes.io/docs/tasks/administer-cluster/migrating-from-dockershim/find-out-runtime-you-use/) · Read
    - [ ] [Troubleshooting CNI plugin-related errors](https://kubernetes.io/docs/tasks/administer-cluster/migrating-from-dockershim/troubleshooting-cni-plugin-related-errors/) · Read
    - [ ] [Check whether dockershim removal affects you](https://kubernetes.io/docs/tasks/administer-cluster/migrating-from-dockershim/check-if-dockershim-removal-affects-you/) · Read
    - [ ] [Migrating telemetry and security agents from dockershim](https://kubernetes.io/docs/tasks/administer-cluster/migrating-from-dockershim/migrating-telemetry-and-security-agents/) · Read
  - [ ] [Generate Certificates Manually](https://kubernetes.io/docs/tasks/administer-cluster/certificates/) · Lab
  - [ ] [Manage Memory, CPU, and API Resources](https://kubernetes.io/docs/tasks/administer-cluster/manage-resources/) · Lab
    - [ ] [Configure Default Memory Requests and Limits for a Namespace](https://kubernetes.io/docs/tasks/administer-cluster/manage-resources/memory-default-namespace/) · Lab
    - [ ] [Configure Default CPU Requests and Limits for a Namespace](https://kubernetes.io/docs/tasks/administer-cluster/manage-resources/cpu-default-namespace/) · Lab
    - [ ] [Configure Minimum and Maximum Memory Constraints for a Namespace](https://kubernetes.io/docs/tasks/administer-cluster/manage-resources/memory-constraint-namespace/) · Lab
    - [ ] [Configure Minimum and Maximum CPU Constraints for a Namespace](https://kubernetes.io/docs/tasks/administer-cluster/manage-resources/cpu-constraint-namespace/) · Lab
    - [ ] [Configure Memory and CPU Quotas for a Namespace](https://kubernetes.io/docs/tasks/administer-cluster/manage-resources/quota-memory-cpu-namespace/) · Lab
    - [ ] [Configure a Pod Quota for a Namespace](https://kubernetes.io/docs/tasks/administer-cluster/manage-resources/quota-pod-namespace/) · Lab
  - [ ] [Install a Network Policy Provider](https://kubernetes.io/docs/tasks/administer-cluster/network-policy-provider/) · Lab
    - [ ] [Use Antrea for NetworkPolicy](https://kubernetes.io/docs/tasks/administer-cluster/network-policy-provider/antrea-network-policy/) · Lab
    - [ ] [Use Calico for NetworkPolicy](https://kubernetes.io/docs/tasks/administer-cluster/network-policy-provider/calico-network-policy/) · Lab
    - [ ] [Use Cilium for NetworkPolicy](https://kubernetes.io/docs/tasks/administer-cluster/network-policy-provider/cilium-network-policy/) · Lab
    - [ ] [Use Kube-router for NetworkPolicy](https://kubernetes.io/docs/tasks/administer-cluster/network-policy-provider/kube-router-network-policy/) · Lab
  - [ ] [Shutting Down and Restarting Clusters](https://kubernetes.io/docs/tasks/administer-cluster/cluster-shutdown-and-restart/) · Lab
  - [ ] [Access Clusters Using the Kubernetes API](https://kubernetes.io/docs/tasks/administer-cluster/access-cluster-api/) · Lab
  - [ ] [Enable Or Disable Feature Gates](https://kubernetes.io/docs/tasks/administer-cluster/configure-feature-gates/) · Lab
  - [ ] [Advertise Extended Resources for a Node](https://kubernetes.io/docs/tasks/administer-cluster/extended-resource-node/) · Lab
  - [ ] [Autoscale the DNS Service in a Cluster](https://kubernetes.io/docs/tasks/administer-cluster/dns-horizontal-autoscaling/) · Lab
  - [ ] [Change the Access Mode of a PersistentVolume to ReadWriteOncePod](https://kubernetes.io/docs/tasks/administer-cluster/change-pv-access-mode-readwriteoncepod/) · Lab
  - [ ] [Change the default StorageClass](https://kubernetes.io/docs/tasks/administer-cluster/change-default-storage-class/) · Lab
  - [ ] [Switching from Polling to CRI Event-based Updates to Container Status](https://kubernetes.io/docs/tasks/administer-cluster/switch-to-evented-pleg/) · Lab
  - [ ] [Change the Reclaim Policy of a PersistentVolume](https://kubernetes.io/docs/tasks/administer-cluster/change-pv-reclaim-policy/) · Lab
  - [ ] [Cloud Controller Manager Administration](https://kubernetes.io/docs/tasks/administer-cluster/running-cloud-controller/) · Read
  - [ ] [Configure a kubelet image credential provider](https://kubernetes.io/docs/tasks/administer-cluster/kubelet-credential-provider/) · Lab
  - [ ] [Configure Quotas for API Objects](https://kubernetes.io/docs/tasks/administer-cluster/quota-api-object/) · Lab
  - [ ] [Control CPU Management Policies on the Node](https://kubernetes.io/docs/tasks/administer-cluster/cpu-management-policies/) · Lab
  - [ ] [Control Memory Management Policies on a Node](https://kubernetes.io/docs/tasks/administer-cluster/memory-manager/) · Lab
  - [ ] [Control Topology Management Policies on a node](https://kubernetes.io/docs/tasks/administer-cluster/topology-manager/) · Lab
  - [ ] [Customizing DNS Service](https://kubernetes.io/docs/tasks/administer-cluster/dns-custom-nameservers/) · Lab
  - [ ] [Debugging DNS Resolution](https://kubernetes.io/docs/tasks/administer-cluster/dns-debugging-resolution/) · Lab
  - [ ] [Declare Network Policy](https://kubernetes.io/docs/tasks/administer-cluster/declare-network-policy/) · Lab · Block traffic, then allow only what is needed
  - [ ] [Developing Cloud Controller Manager](https://kubernetes.io/docs/tasks/administer-cluster/developing-cloud-controller-manager/) · Read
  - [ ] [Enable Or Disable A Kubernetes API](https://kubernetes.io/docs/tasks/administer-cluster/enable-disable-api/) · Lab
  - [ ] [Encrypting Confidential Data at Rest](https://kubernetes.io/docs/tasks/administer-cluster/encrypt-data/) · Lab
  - [ ] [Decrypt Confidential Data that is Already Encrypted at Rest](https://kubernetes.io/docs/tasks/administer-cluster/decrypt-data/) · Lab
  - [ ] [Guaranteed Scheduling For Critical Add-On Pods](https://kubernetes.io/docs/tasks/administer-cluster/guaranteed-scheduling-critical-addon-pods/) · Lab
  - [ ] [IP Masquerade Agent User Guide](https://kubernetes.io/docs/tasks/administer-cluster/ip-masq-agent/) · Lab
  - [ ] [Limit Storage Consumption](https://kubernetes.io/docs/tasks/administer-cluster/limit-storage-consumption/) · Lab
  - [ ] [Migrate Replicated Control Plane To Use Cloud Controller Manager](https://kubernetes.io/docs/tasks/administer-cluster/controller-manager-leader-migration/) · Lab
  - [ ] [Operating etcd clusters for Kubernetes](https://kubernetes.io/docs/tasks/administer-cluster/configure-upgrade-etcd/) · Lab
  - [ ] [Reserve Compute Resources for System Daemons](https://kubernetes.io/docs/tasks/administer-cluster/reserve-compute-resources/) · Lab
  - [ ] [Running Kubernetes Node Components as a Non-root User](https://kubernetes.io/docs/tasks/administer-cluster/kubelet-in-userns/) · Lab
  - [ ] [Safely Drain a Node](https://kubernetes.io/docs/tasks/administer-cluster/safely-drain-node/) · Lab · Drain a worker under load
  - [ ] [Securing a Cluster](https://kubernetes.io/docs/tasks/administer-cluster/securing-a-cluster/) · Lab
  - [ ] [Harden Dynamic Resource Allocation in Your Cluster](https://kubernetes.io/docs/tasks/administer-cluster/hardening-dra/) · Lab
  - [ ] [Set Kubelet Parameters Via A Configuration File](https://kubernetes.io/docs/tasks/administer-cluster/kubelet-config-file/) · Lab
  - [ ] [Share a Cluster with Namespaces](https://kubernetes.io/docs/tasks/administer-cluster/namespaces/) · Lab
  - [ ] [Upgrade A Cluster](https://kubernetes.io/docs/tasks/administer-cluster/cluster-upgrade/) · Lab
  - [ ] [Use Cascading Deletion in a Cluster](https://kubernetes.io/docs/tasks/administer-cluster/use-cascading-deletion/) · Lab
  - [ ] [Using a KMS provider for data encryption](https://kubernetes.io/docs/tasks/administer-cluster/kms-provider/) · Lab
  - [ ] [Using CoreDNS for Service Discovery](https://kubernetes.io/docs/tasks/administer-cluster/coredns/) · Lab
  - [ ] [Using NodeLocal DNSCache in Kubernetes Clusters](https://kubernetes.io/docs/tasks/administer-cluster/nodelocaldns/) · Lab
  - [ ] [Using sysctls in a Kubernetes Cluster](https://kubernetes.io/docs/tasks/administer-cluster/sysctl-cluster/) · Lab
  - [ ] [Verify Signed Kubernetes Artifacts](https://kubernetes.io/docs/tasks/administer-cluster/verify-signed-artifacts/) · Lab

## Configure Pods and Containers

Section exercise: Apply to an ExpressPay Pod

- [ ] [Configure Pods and Containers](https://kubernetes.io/docs/tasks/configure-pod-container/) · ExpressPay
  - [ ] [Assign Memory Resources to Containers and Pods](https://kubernetes.io/docs/tasks/configure-pod-container/assign-memory-resource/) · ExpressPay · Set memory limits on merchant-service
  - [ ] [Assign CPU Resources to Containers and Pods](https://kubernetes.io/docs/tasks/configure-pod-container/assign-cpu-resource/) · ExpressPay · Set CPU limits and load test
  - [ ] [Assign Devices to Pods and Containers](https://kubernetes.io/docs/tasks/configure-pod-container/assign-resources/) · ExpressPay
    - [ ] [Set Up DRA in a Cluster](https://kubernetes.io/docs/tasks/configure-pod-container/assign-resources/set-up-dra-cluster/) · Lab
    - [ ] [Allocate Devices to Workloads with DRA](https://kubernetes.io/docs/tasks/configure-pod-container/assign-resources/allocate-devices-dra/) · Lab
    - [ ] [Access DRA Device Metadata](https://kubernetes.io/docs/tasks/configure-pod-container/assign-resources/access-dra-device-metadata/) · Lab
  - [ ] [Assign Pod-level CPU and memory resources](https://kubernetes.io/docs/tasks/configure-pod-container/assign-pod-level-resources/) · ExpressPay
  - [ ] [Configure GMSA for Windows Pods and containers](https://kubernetes.io/docs/tasks/configure-pod-container/configure-gmsa/) · Read
  - [ ] [Resize CPU and Memory Resources assigned to Containers](https://kubernetes.io/docs/tasks/configure-pod-container/resize-container-resources/) · ExpressPay
  - [ ] [Resize CPU and Memory Resources assigned to Pods](https://kubernetes.io/docs/tasks/configure-pod-container/resize-pod-resources/) · ExpressPay
  - [ ] [Configure RunAsUserName for Windows pods and containers](https://kubernetes.io/docs/tasks/configure-pod-container/configure-runasusername/) · Read
  - [ ] [Create a Windows HostProcess Pod](https://kubernetes.io/docs/tasks/configure-pod-container/create-hostprocess-pod/) · Read
  - [ ] [Configure Quality of Service for Pods](https://kubernetes.io/docs/tasks/configure-pod-container/quality-service-pod/) · ExpressPay
  - [ ] [Assign Extended Resources to a Container](https://kubernetes.io/docs/tasks/configure-pod-container/extended-resource/) · ExpressPay
  - [ ] [Configure a Pod to Use a Volume for Storage](https://kubernetes.io/docs/tasks/configure-pod-container/configure-volume-storage/) · ExpressPay
  - [ ] [Configure a Pod to Use a Projected Volume for Storage](https://kubernetes.io/docs/tasks/configure-pod-container/configure-projected-volume-storage/) · ExpressPay
  - [ ] [Configure a Security Context for a Pod or Container](https://kubernetes.io/docs/tasks/configure-pod-container/security-context/) · ExpressPay · Run as non-root with a read-only filesystem
  - [ ] [Configure Service Accounts for Pods](https://kubernetes.io/docs/tasks/configure-pod-container/configure-service-account/) · ExpressPay
  - [ ] [Pull an Image from a Private Registry](https://kubernetes.io/docs/tasks/configure-pod-container/pull-image-private-registry/) · ExpressPay
  - [ ] [Configure Liveness, Readiness and Startup Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/) · ExpressPay · Tune probes for a slow Java start · **Started**
  - [ ] [Assign Pods to Nodes](https://kubernetes.io/docs/tasks/configure-pod-container/assign-pods-nodes/) · ExpressPay
  - [ ] [Assign Pods to Nodes using Node Affinity](https://kubernetes.io/docs/tasks/configure-pod-container/assign-pods-nodes-using-node-affinity/) · ExpressPay
  - [ ] [Configure Pod Initialization](https://kubernetes.io/docs/tasks/configure-pod-container/configure-pod-initialization/) · ExpressPay
  - [ ] [Attach Handlers to Container Lifecycle Events](https://kubernetes.io/docs/tasks/configure-pod-container/attach-handler-lifecycle-event/) · ExpressPay
  - [ ] [Configure a Pod to Use a ConfigMap](https://kubernetes.io/docs/tasks/configure-pod-container/configure-pod-configmap/) · ExpressPay · Mount configuration as variables and files
  - [ ] [Share Process Namespace between Containers in a Pod](https://kubernetes.io/docs/tasks/configure-pod-container/share-process-namespace/) · ExpressPay
  - [ ] [Use a User Namespace With a Pod](https://kubernetes.io/docs/tasks/configure-pod-container/user-namespaces/) · ExpressPay
  - [ ] [Use an Image Volume With a Pod](https://kubernetes.io/docs/tasks/configure-pod-container/image-volumes/) · ExpressPay
  - [ ] [Set Permissions on an emptyDir Volume](https://kubernetes.io/docs/tasks/configure-pod-container/configure-emptydir-volume-mode/) · ExpressPay
  - [ ] [Set Bind Mount Options on Volume Mounts](https://kubernetes.io/docs/tasks/configure-pod-container/configure-bind-mount-options/) · ExpressPay
  - [ ] [Create static Pods](https://kubernetes.io/docs/tasks/configure-pod-container/static-pod/) · ExpressPay
  - [ ] [Translate a Docker Compose File to Kubernetes Resources](https://kubernetes.io/docs/tasks/configure-pod-container/translate-compose-kubernetes/) · ExpressPay · Compare with our compose.yaml
  - [ ] [Enforce Pod Security Standards by Configuring the Built-in Admission Controller](https://kubernetes.io/docs/tasks/configure-pod-container/enforce-standards-admission-controller/) · ExpressPay
  - [ ] [Enforce Pod Security Standards with Namespace Labels](https://kubernetes.io/docs/tasks/configure-pod-container/enforce-standards-namespace-labels/) · ExpressPay
  - [ ] [Migrate from PodSecurityPolicy to the Built-In PodSecurity Admission Controller](https://kubernetes.io/docs/tasks/configure-pod-container/migrate-from-psp/) · ExpressPay

## Monitoring, Logging, and Debugging

Section exercise: Break a service on purpose, then diagnose it

- [ ] [Monitoring, Logging, and Debugging](https://kubernetes.io/docs/tasks/debug/) · ExpressPay
  - [ ] [Logging in Kubernetes](https://kubernetes.io/docs/tasks/debug/logging/) · ExpressPay
  - [ ] [Monitoring in Kubernetes](https://kubernetes.io/docs/tasks/debug/monitoring/) · ExpressPay
  - [ ] [Troubleshooting Applications](https://kubernetes.io/docs/tasks/debug/debug-application/) · ExpressPay
    - [ ] [Debug Pods](https://kubernetes.io/docs/tasks/debug/debug-application/debug-pods/) · ExpressPay
    - [ ] [Debug Services](https://kubernetes.io/docs/tasks/debug/debug-application/debug-service/) · ExpressPay
    - [ ] [Debug a StatefulSet](https://kubernetes.io/docs/tasks/debug/debug-application/debug-statefulset/) · ExpressPay
    - [ ] [Determine the Reason for Pod Failure](https://kubernetes.io/docs/tasks/debug/debug-application/determine-reason-pod-failure/) · ExpressPay
    - [ ] [Debug Init Containers](https://kubernetes.io/docs/tasks/debug/debug-application/debug-init-containers/) · ExpressPay
    - [ ] [Debug Running Pods](https://kubernetes.io/docs/tasks/debug/debug-application/debug-running-pod/) · ExpressPay
    - [ ] [Get a Shell to a Running Container](https://kubernetes.io/docs/tasks/debug/debug-application/get-shell-running-container/) · ExpressPay
  - [ ] [Troubleshooting Clusters](https://kubernetes.io/docs/tasks/debug/debug-cluster/) · ExpressPay
    - [ ] [Troubleshooting kubectl](https://kubernetes.io/docs/tasks/debug/debug-cluster/troubleshoot-kubectl/) · ExpressPay
    - [ ] [Resource metrics pipeline](https://kubernetes.io/docs/tasks/debug/debug-cluster/resource-metrics-pipeline/) · ExpressPay
    - [ ] [Tools for Monitoring Resources](https://kubernetes.io/docs/tasks/debug/debug-cluster/resource-usage-monitoring/) · ExpressPay
    - [ ] [Monitor Node Health](https://kubernetes.io/docs/tasks/debug/debug-cluster/monitor-node-health/) · ExpressPay
    - [ ] [Debugging Kubernetes nodes with crictl](https://kubernetes.io/docs/tasks/debug/debug-cluster/crictl/) · ExpressPay
    - [ ] [Troubleshooting Topology Management](https://kubernetes.io/docs/tasks/debug/debug-cluster/topology/) · ExpressPay
    - [ ] [Auditing](https://kubernetes.io/docs/tasks/debug/debug-cluster/audit/) · ExpressPay
    - [ ] [Debugging Kubernetes Nodes With Kubectl](https://kubernetes.io/docs/tasks/debug/debug-cluster/kubectl-node-debug/) · ExpressPay
    - [ ] [Developing and debugging services locally using telepresence](https://kubernetes.io/docs/tasks/debug/debug-cluster/local-debugging/) · ExpressPay
    - [ ] [Windows debugging tips](https://kubernetes.io/docs/tasks/debug/debug-cluster/windows/) · Read

## Manage Kubernetes Objects

Section exercise: Manage the k8s/ folder this way

- [ ] [Manage Kubernetes Objects](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/) · ExpressPay
  - [ ] [Declarative Management of Kubernetes Objects Using Configuration Files](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/declarative-config/) · ExpressPay
  - [ ] [Declarative Management of Kubernetes Objects Using Kustomize](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/kustomization/) · ExpressPay
  - [ ] [Managing Kubernetes Objects Using Imperative Commands](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/imperative-command/) · ExpressPay
  - [ ] [Imperative Management of Kubernetes Objects Using Configuration Files](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/imperative-config/) · ExpressPay
  - [ ] [Update API Objects in Place Using kubectl patch](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/update-api-object-kubectl-patch/) · ExpressPay
  - [ ] [Migrate Kubernetes Objects Using Storage Version Migration](https://kubernetes.io/docs/tasks/manage-kubernetes-objects/storage-version-migration/) · ExpressPay

## Managing Secrets

Section exercise: Manage merchant-service secrets this way

- [ ] [Managing Secrets](https://kubernetes.io/docs/tasks/configmap-secret/) · ExpressPay
  - [ ] [Managing Secrets using kubectl](https://kubernetes.io/docs/tasks/configmap-secret/managing-secret-using-kubectl/) · ExpressPay · **Started**
  - [ ] [Managing Secrets using Configuration File](https://kubernetes.io/docs/tasks/configmap-secret/managing-secret-using-config-file/) · ExpressPay
  - [ ] [Managing Secrets using Kustomize](https://kubernetes.io/docs/tasks/configmap-secret/managing-secret-using-kustomize/) · ExpressPay

## Inject Data Into Applications

Section exercise: Pass data into an ExpressPay Pod

- [ ] [Inject Data Into Applications](https://kubernetes.io/docs/tasks/inject-data-application/) · ExpressPay
  - [ ] [Define a Command and Arguments for a Container](https://kubernetes.io/docs/tasks/inject-data-application/define-command-argument-container/) · ExpressPay
  - [ ] [Define Dependent Environment Variables](https://kubernetes.io/docs/tasks/inject-data-application/define-interdependent-environment-variables/) · ExpressPay
  - [ ] [Define Environment Variables for a Container](https://kubernetes.io/docs/tasks/inject-data-application/define-environment-variable-container/) · ExpressPay
  - [ ] [Define Environment Variable Values Using An Init Container](https://kubernetes.io/docs/tasks/inject-data-application/define-environment-variable-via-file/) · ExpressPay
  - [ ] [Expose Pod Information to Containers Through Environment Variables](https://kubernetes.io/docs/tasks/inject-data-application/environment-variable-expose-pod-information/) · ExpressPay
  - [ ] [Expose Pod Information to Containers Through Files](https://kubernetes.io/docs/tasks/inject-data-application/downward-api-volume-expose-pod-information/) · ExpressPay
  - [ ] [Distribute Credentials Securely Using Secrets](https://kubernetes.io/docs/tasks/inject-data-application/distribute-credentials-secure/) · ExpressPay

## Run Applications

Section exercise: Run and scale ExpressPay services

- [ ] [Run Applications](https://kubernetes.io/docs/tasks/run-application/) · ExpressPay
  - [ ] [Run a Stateless Application Using a Deployment](https://kubernetes.io/docs/tasks/run-application/run-stateless-application-deployment/) · ExpressPay · Deploy order-service · **Started**
  - [ ] [Horizontal Manual Scaling for a Deployment](https://kubernetes.io/docs/tasks/run-application/scale-deployment/) · ExpressPay · Run 3 replicas and watch traffic spread
  - [ ] [Update a Deployment Without Downtime](https://kubernetes.io/docs/tasks/run-application/update-deployment-rolling/) · ExpressPay · Update to image 0.2 under load
  - [ ] [Run a Single-Instance Stateful Application](https://kubernetes.io/docs/tasks/run-application/run-single-instance-stateful-application/) · ExpressPay
  - [ ] [Run a Replicated Stateful Application](https://kubernetes.io/docs/tasks/run-application/run-replicated-stateful-application/) · ExpressPay
  - [ ] [Scale a StatefulSet](https://kubernetes.io/docs/tasks/run-application/scale-stateful-set/) · ExpressPay
  - [ ] [Delete a StatefulSet](https://kubernetes.io/docs/tasks/run-application/delete-stateful-set/) · ExpressPay
  - [ ] [Force Delete StatefulSet Pods](https://kubernetes.io/docs/tasks/run-application/force-delete-stateful-set-pod/) · ExpressPay
  - [ ] [HorizontalPodAutoscaler Walkthrough](https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale-walkthrough/) · ExpressPay · Install Metrics Server and autoscale
  - [ ] [Specifying a Disruption Budget for your Application](https://kubernetes.io/docs/tasks/run-application/configure-pdb/) · ExpressPay · Add a disruption budget
  - [ ] [Accessing the Kubernetes API from a Pod](https://kubernetes.io/docs/tasks/run-application/access-api-from-pod/) · ExpressPay

## Run Jobs

Section exercise: Create jobs such as order expiry or cleanup

- [ ] [Run Jobs](https://kubernetes.io/docs/tasks/job/) · ExpressPay
  - [ ] [Running Automated Tasks with a CronJob](https://kubernetes.io/docs/tasks/job/automated-tasks-with-cron-jobs/) · ExpressPay
  - [ ] [Coarse Parallel Processing Using a Work Queue](https://kubernetes.io/docs/tasks/job/coarse-parallel-processing-work-queue/) · ExpressPay
  - [ ] [Fine Parallel Processing Using a Work Queue](https://kubernetes.io/docs/tasks/job/fine-parallel-processing-work-queue/) · ExpressPay
  - [ ] [Indexed Job for Parallel Processing with Static Work Assignment](https://kubernetes.io/docs/tasks/job/indexed-parallel-processing-static/) · ExpressPay
  - [ ] [Job with Pod-to-Pod Communication](https://kubernetes.io/docs/tasks/job/job-with-pod-to-pod-communication/) · ExpressPay
  - [ ] [Parallel Processing using Expansions](https://kubernetes.io/docs/tasks/job/parallel-processing-expansion/) · ExpressPay
  - [ ] [Handling retriable and non-retriable pod failures with Pod failure policy](https://kubernetes.io/docs/tasks/job/pod-failure-policy/) · ExpressPay

## Access Applications in a Cluster

Section exercise: Reach ExpressPay services this way

- [ ] [Access Applications in a Cluster](https://kubernetes.io/docs/tasks/access-application-cluster/) · ExpressPay
  - [ ] [Deploy and Access the Kubernetes Dashboard](https://kubernetes.io/docs/tasks/access-application-cluster/web-ui-dashboard/) · ExpressPay
  - [ ] [Accessing Clusters](https://kubernetes.io/docs/tasks/access-application-cluster/access-cluster/) · ExpressPay
  - [ ] [Configure Access to a Single Cluster](https://kubernetes.io/docs/tasks/access-application-cluster/configure-access-single-cluster/) · ExpressPay
  - [ ] [Configure Access to Multiple Clusters](https://kubernetes.io/docs/tasks/access-application-cluster/configure-access-multiple-clusters/) · ExpressPay
  - [ ] [Use Port Forwarding to Access Applications in a Cluster](https://kubernetes.io/docs/tasks/access-application-cluster/port-forward-access-application-cluster/) · ExpressPay · Port-forward to a service
  - [ ] [Use a Service to Access an Application in a Cluster](https://kubernetes.io/docs/tasks/access-application-cluster/service-access-application-cluster/) · ExpressPay
  - [ ] [Connect a Frontend to a Backend Using Services](https://kubernetes.io/docs/tasks/access-application-cluster/connecting-frontend-backend/) · ExpressPay
  - [ ] [Create an External Load Balancer](https://kubernetes.io/docs/tasks/access-application-cluster/create-external-load-balancer/) · ExpressPay
  - [ ] [List All Container Images Running in a Cluster](https://kubernetes.io/docs/tasks/access-application-cluster/list-all-running-container-images/) · ExpressPay
  - [ ] [Communicate Between Containers in the Same Pod Using a Shared Volume](https://kubernetes.io/docs/tasks/access-application-cluster/communicate-containers-same-pod-shared-volume/) · ExpressPay
  - [ ] [Configure DNS for a Cluster](https://kubernetes.io/docs/tasks/access-application-cluster/configure-dns-cluster/) · ExpressPay
  - [ ] [Access Services Running on Clusters](https://kubernetes.io/docs/tasks/access-application-cluster/access-cluster-services/) · ExpressPay

## Extend Kubernetes

Section exercise: Practise on a lab cluster

- [ ] [Extend Kubernetes](https://kubernetes.io/docs/tasks/extend-kubernetes/) · Lab
  - [ ] [Configure the Aggregation Layer](https://kubernetes.io/docs/tasks/extend-kubernetes/configure-aggregation-layer/) · Lab
  - [ ] [Use Custom Resources](https://kubernetes.io/docs/tasks/extend-kubernetes/custom-resources/) · Lab · Define a `Merchant` custom resource
    - [ ] [Extend the Kubernetes API with CustomResourceDefinitions](https://kubernetes.io/docs/tasks/extend-kubernetes/custom-resources/custom-resource-definitions/) · Lab
    - [ ] [Versions in CustomResourceDefinitions](https://kubernetes.io/docs/tasks/extend-kubernetes/custom-resources/custom-resource-definition-versioning/) · Lab
  - [ ] [Set up an Extension API Server](https://kubernetes.io/docs/tasks/extend-kubernetes/setup-extension-api-server/) · Lab
  - [ ] [Configure Multiple Schedulers](https://kubernetes.io/docs/tasks/extend-kubernetes/configure-multiple-schedulers/) · Lab
  - [ ] [Use an HTTP Proxy to Access the Kubernetes API](https://kubernetes.io/docs/tasks/extend-kubernetes/http-proxy-access-api/) · Lab
  - [ ] [Use a SOCKS5 Proxy to Access the Kubernetes API](https://kubernetes.io/docs/tasks/extend-kubernetes/socks5-proxy-access-api/) · Lab
  - [ ] [Set up Konnectivity service](https://kubernetes.io/docs/tasks/extend-kubernetes/setup-konnectivity/) · Lab

## TLS

Section exercise: Practise on a lab cluster

- [ ] [TLS](https://kubernetes.io/docs/tasks/tls/) · Lab
  - [ ] [Issue a Certificate for a Kubernetes API Client Using a CertificateSigningRequest](https://kubernetes.io/docs/tasks/tls/certificate-issue-client-csr/) · Lab
  - [ ] [Configure Certificate Rotation for the Kubelet](https://kubernetes.io/docs/tasks/tls/certificate-rotation/) · Lab
  - [ ] [Manage TLS Certificates in a Cluster](https://kubernetes.io/docs/tasks/tls/managing-tls-in-a-cluster/) · Lab
  - [ ] [Manual Rotation of CA Certificates](https://kubernetes.io/docs/tasks/tls/manual-rotation-of-ca-certificates/) · Lab

## Manage Cluster Daemons

Section exercise: Run a log collector on every node

- [ ] [Manage Cluster Daemons](https://kubernetes.io/docs/tasks/manage-daemon/) · ExpressPay
  - [ ] [Building a Basic DaemonSet](https://kubernetes.io/docs/tasks/manage-daemon/create-daemon-set/) · ExpressPay
  - [ ] [Perform a Rolling Update on a DaemonSet](https://kubernetes.io/docs/tasks/manage-daemon/update-daemon-set/) · ExpressPay
  - [ ] [Perform a Rollback on a DaemonSet](https://kubernetes.io/docs/tasks/manage-daemon/rollback-daemon-set/) · ExpressPay
  - [ ] [Running Pods on Only Some Nodes](https://kubernetes.io/docs/tasks/manage-daemon/pods-some-nodes/) · ExpressPay

## Networking

Section exercise: Practise on a lab cluster

- [ ] [Networking](https://kubernetes.io/docs/tasks/network/) · Lab
  - [ ] [Adding entries to Pod /etc/hosts with HostAliases](https://kubernetes.io/docs/tasks/network/customize-hosts-file-for-pods/) · Lab
  - [ ] [Extend Service IP Ranges](https://kubernetes.io/docs/tasks/network/extend-service-ip-ranges/) · Lab
  - [ ] [Kubernetes Default ServiceCIDR Reconfiguration](https://kubernetes.io/docs/tasks/network/reconfigure-default-service-ip-ranges/) · Lab
  - [ ] [Validate IPv4/IPv6 dual-stack](https://kubernetes.io/docs/tasks/network/validate-dual-stack/) · Lab

## Extend Kubectl

Section exercise: Write a small kubectl plugin

  - [ ] [Extend kubectl with plugins](https://kubernetes.io/docs/tasks/extend-kubectl/kubectl-plugins/) · ExpressPay

## Manage Hugepages

Section exercise: Needs node setup; try in a lab or read

  - [ ] [Manage HugePages](https://kubernetes.io/docs/tasks/manage-hugepages/scheduling-hugepages/) · Lab

## Manage Gpus

Section exercise: Read only: needs GPU hardware

  - [ ] [Schedule GPUs](https://kubernetes.io/docs/tasks/manage-gpus/scheduling-gpus/) · Read
