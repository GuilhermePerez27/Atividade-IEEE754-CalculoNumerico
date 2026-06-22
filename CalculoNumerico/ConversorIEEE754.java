

public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Insira um número na base 10 para transformação em Binário na representação IEEE 754");
    double numero = scanner.nextDouble();
    System.out.println("--- Convertendo o numero: " + numero + " ---");
    converterParaIEEE754(numero);
    }

public static void converterParaIEEE754(double num) {
    //Verificando o bit de sinal (Se for positivo = 0, negativo = 1)
    int sinal = 0;
    if (num < 0) {
        sinal = 1;
        num = -num;
    }

    // Se o número for exatamente 0
    if (num == 0.0) {
        exibirResultado(sinal, "00000000", "00000000000000000000000");
        return;
    }

    //Separando a parte inteira da fracionária para transformar separadamente em binário
    long parteInteira = (long) num;
    double parteFracionaria = num - parteInteira;

    // Transformando a parte inteira em binária
    String binInteiro = "";
    if (parteInteira == 0) {
        binInteiro = "0";
    } else {
        long dividendo = parteInteira;
        while (dividendo > 0) {
            binInteiro = (dividendo % 2) + binInteiro;
            dividendo = dividendo / 2;
        }
    }

    // Convertendo a parte fracionária com limite para não aceitar um número infinito de casas
    String binFracionario = "";
    double parteFrac = parteFracionaria;
    for (int i = 0; i < 50; i++) {
        if (parteFrac == 0) break;
        parteFrac *= 2;
        int bit = (int) parteFrac; //pegando os números antes da vírgula
        binFracionario += bit;
        parteFrac -= bit;
    }

    // Normalização
    int expoenteReal = 0;
    String mantissaBruta = "";

    if (parteInteira > 0) {
        // Se tiver parte inteira, a vírgula anda para a esquerda
        expoenteReal = binInteiro.length() - 1;
        // A mantissa bruta pega o resto da parte inteira (retirando o primeiro 1) + a parte fracionária
        mantissaBruta = binInteiro.substring(1) + binFracionario;
    } else {
        // Se for 0.xxxx, a vírgula anda para a direita procurando o primeiro '1'
        int primeiroUm = binFracionario.indexOf('1');
        expoenteReal = -(primeiroUm + 1);
        // A mantissa bruta pega tudo após esse primeiro '1'
        mantissaBruta = binFracionario.substring(primeiroUm + 1);
    }

    // Calculando o Expoente com o Bias (127)
    int expoenteComBias = expoenteReal + 127;

    // Convertendo o expoente com bias para binário de 8 bits
    String binExpoente = "";
    int tempExp = expoenteComBias;
    for (int i = 0; i < 8; i++) {
        binExpoente = (tempExp % 2) + binExpoente;
        tempExp /= 2;
    }

    // Ajustando a Mantissa para exatamente 23 bits por arredondamento
    String binMantissa = "";

    if (mantissaBruta.length() < 23) {
        // Se for menor, apenas preenche com zeros à direita (não muda o valor)
        binMantissa = mantissaBruta;
        while (binMantissa.length() < 23) {
            binMantissa += "0";
        }
    } else if (mantissaBruta.length() == 23) {
        // Se for exatamente 23, não precisa mexer
        binMantissa = mantissaBruta;
    } else {
        // Se for maior que 23, precisamos analisar o bit de corte para arredondar
        String parte23Bits = mantissaBruta.substring(0, 23);
        char bitDeCorte = mantissaBruta.charAt(23); // O 24º bit

        if (bitDeCorte == '0') {
            // Se o próximo bit for '0', arredonda para baixo
            binMantissa = parte23Bits;
        } else {
            // Se o próximo bit for 1, precisamos somar 1 binário aos 23 bits
            char[] bits = parte23Bits.toCharArray();
            int vaiUm = 1;

            // Percorre os 23 bits de trás para frente somando 1
            for (int i = 22; i >= 0; i--) {
                if (bits[i] == '1' && vaiUm == 1) {
                    bits[i] = '0';
                    vaiUm = 1;
                } else if (bits[i] == '0' && vaiUm == 1) {
                    bits[i] = '1';
                    vaiUm = 0;
                    break; // Se zerou, podemos parar a soma
                }
            }

            binMantissa = new String(bits);

            if (vaiUm == 1) {
                binMantissa = new String(bits);
            }
        }
    }

    // Exibir os campos resultantes
    exibirResultado(sinal, binExpoente, binMantissa);
}

private static void exibirResultado(int sinal, String expoente, String mantissa) {
    String resultadoCompleto = sinal + expoente + mantissa;
     System.out.println("Sinal (1 bit)   : " + sinal);
     System.out.println("Expoente (8b)   : " + expoente);
     System.out.println("Mantissa (23b)  : " + mantissa);
     System.out.println("Binario 32 bits : " + resultadoCompleto);
}


