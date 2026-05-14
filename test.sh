#!/bin/bash

# Script para ejecutar todos los drivers con todos los tests
# Autor: Victor Ariño

# Eliminamos set -e para manejar los errores manualmente
# set -e  

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para imprimir headers
print_header() {
    echo -e "\n${BLUE}========================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}========================================${NC}\n"
}

# Función para imprimir éxito
print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

# Función para imprimir error
print_error() {
    echo -e "${RED}✗ $1${NC}"
}

# Función para imprimir warning
print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

# Verificar que estamos en el directorio correcto
if [ ! -d "FONTS" ] || [ ! -d "EXE" ]; then
    print_error "Error: Este script debe ejecutarse desde la raíz del proyecto"
    exit 1
fi

# Compilar el proyecto si es necesario
print_header "COMPILANDO PROYECTO"
if [ -f "compileNoDocs.sh" ]; then
    ./compileNoDocs.sh
    print_success "Compilación completada"
else
    print_warning "compileNoDocs.sh no encontrado, asumiendo que ya está compilado"
fi

# Verificar que existe el directorio CLASS
if [ ! -d "EXE/CLASS" ]; then
    print_error "Error: Directorio EXE/CLASS no encontrado"
    print_error "Por favor, compile el proyecto primero"
    exit 1
fi

# Contador de tests
TOTAL_DRIVERS=0
PASSED_DRIVERS=0
FAILED_DRIVERS=0

# Array para almacenar drivers fallidos
FAILED_DRIVER_LIST=()

# Función para ejecutar un driver
run_driver() {
    local driver_name=$1
    local driver_class=$2
    local mode=${3:-auto}

    TOTAL_DRIVERS=$((TOTAL_DRIVERS + 1))

    print_header "EJECUTANDO: $driver_name (modo: $mode)"

    # Capturamos el código de salida sin que el script termine
    if java -cp "EXE/CLASS:FONTS/lib/gson.jar" "$driver_class" "$mode"; then
        print_success "$driver_name completado exitosamente"
        PASSED_DRIVERS=$((PASSED_DRIVERS + 1))
        return 0
    else
        print_error "$driver_name falló"
        FAILED_DRIVERS=$((FAILED_DRIVERS + 1))
        FAILED_DRIVER_LIST+=("$driver_name")
        return 1
    fi
}


# Determinar modo de ejecución (auto por defecto, generate si se pasa como argumento)
MODE="auto"
if [ "$1" == "generate" ]; then
    MODE="generate"
fi

# Ejecutar todos los drivers
print_header "INICIANDO EJECUCIÓN DE TESTS (modo: $MODE)"


# Si el modo es generate, solo ejecutar CtrlDomainGeneralDriver
if [ "$MODE" == "generate" ]; then
    if [ -f "EXE/CLASS/drivers/CtrlDomainGeneralDriver.class" ]; then
        run_driver "CtrlDomainGeneralDriver" "drivers.CtrlDomainGeneralDriver" "$MODE"
    else
        print_warning "CtrlDomainGeneralDriver.class no encontrado, saltando..."
    fi
else
    # CtrlPresentationDriver
    if [ -f "EXE/CLASS/drivers/CtrlPresentationDriver.class" ]; then
        run_driver "CtrlPresentationDriver" "drivers.CtrlPresentationDriver" "auto"
    else
        print_warning "CtrlPresentationDriver.class no encontrado, saltando..."
    fi

    # CtrlPersonDriver
    if [ -f "EXE/CLASS/drivers/CtrlPersonDriver.class" ]; then
        run_driver "CtrlPersonDriver" "drivers.CtrlPersonDriver" "auto"
    else
        print_warning "CtrlPersonDriver.class no encontrado, saltando..."
    fi

    # CtrlDomainGeneralDriver
    if [ -f "EXE/CLASS/drivers/CtrlDomainGeneralDriver.class" ]; then
        run_driver "CtrlDomainGeneralDriver" "drivers.CtrlDomainGeneralDriver" "$MODE"
    else
        print_warning "CtrlDomainGeneralDriver.class no encontrado, saltando..."
    fi

    # QuestionDriver
    if [ -f "EXE/CLASS/drivers/QuestionDriver.class" ]; then
        run_driver "QuestionDriver" "drivers.QuestionDriver" "auto"
    else
        print_warning "QuestionDriver.class no encontrado, saltando..."
    fi

    # ResponseDriver
    if [ -f "EXE/CLASS/drivers/ResponseDriver.class" ]; then
        run_driver "ResponseDriver" "drivers.ResponseDriver" "auto"
    else
        print_warning "ResponseDriver.class no encontrado, saltando..."
    fi

    # TextResponseDriver
    if [ -f "EXE/CLASS/drivers/TextResponseDriver.class" ]; then
        run_driver "TextResponseDriver" "drivers.TextResponseDriver" "auto"
    else
        print_warning "TextResponseDriver.class no encontrado, saltando..."
    fi

    # NumericResponseDriver
    if [ -f "EXE/CLASS/drivers/NumericResponseDriver.class" ]; then
        run_driver "NumericResponseDriver" "drivers.NumericResponseDriver" "auto"
    else
        print_warning "NumericResponseDriver.class no encontrado, saltando..."
    fi
fi


# Resumen final
print_header "RESUMEN DE EJECUCIÓN"
echo -e "Total de drivers ejecutados: ${BLUE}$TOTAL_DRIVERS${NC}"
echo -e "Drivers exitosos: ${GREEN}$PASSED_DRIVERS${NC}"
echo -e "Drivers fallidos: ${RED}$FAILED_DRIVERS${NC}"

if [ $FAILED_DRIVERS -gt 0 ]; then
    echo -e "\n${RED}Drivers que fallaron:${NC}"
    for failed_driver in "${FAILED_DRIVER_LIST[@]}"; do
        echo -e "  ${RED}✗${NC} $failed_driver"
    done
    echo ""
    exit 1
else
    echo -e "\n${GREEN}¡TODOS LOS TESTS PASARON EXITOSAMENTE!${NC}\n"
    exit 0
fi