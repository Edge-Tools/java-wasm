# syntax=docker/dockerfile:1

FROM container-registry.oracle.com/graalvm/native-image:25@sha256:38f835ccb37d4a106c37376a98e8713999077a8c8173d9876505f77da438332c AS builder

ARG BINARYEN_VERSION=129
RUN set -eux; \
    arch="$(uname -m)"; \
    case "$arch" in \
      aarch64|arm64) bn_arch=aarch64; bn_sha=81d46b86b10876ab615eec67e09fcc5615115a7b189cfe3d466725ee36c46ac2 ;; \
      x86_64|amd64)  bn_arch=x86_64;  bn_sha=50b9fa62b9abea752da92ec57e0c555fee578760cd237c40107957715d2976ba ;; \
      *) echo "unsupported arch: $arch" >&2; exit 1 ;; \
    esac; \
    url="https://github.com/WebAssembly/binaryen/releases/download/version_${BINARYEN_VERSION}/binaryen-version_${BINARYEN_VERSION}-${bn_arch}-linux.tar.gz"; \
    curl -fsSL -o /tmp/binaryen.tar.gz "$url"; \
    echo "${bn_sha}  /tmp/binaryen.tar.gz" | sha256sum -c -; \
    mkdir -p /opt/binaryen; \
    tar -xzf /tmp/binaryen.tar.gz -C /opt/binaryen --strip-components=1; \
    rm /tmp/binaryen.tar.gz; \
    ln -s /opt/binaryen/bin/* /usr/local/bin/; \
    wasm-opt --version

WORKDIR /build
COPY src ./src
COPY js ./js
COPY build.sh ./build.sh
RUN bash build.sh

FROM scratch AS exportor
COPY --from=builder /dist /dist
