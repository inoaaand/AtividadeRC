import java.util.Scanner;

public class CalculadoraIP {

    public static int converterParaInt(String ip) {
        int num = Integer.parseInt(ip);
        if (num >= 0 && num <= 255) {
            return num;

        }

        return -1;
    }

    public static int obterMascaraPadrao(String ip) {
        String[] octetos = ip.split("\\.");
        if (octetos.length != 4) {
            return 0;
        }
        int primeiroNumero = converterParaInt(octetos[0]);
        if (primeiroNumero == -1) {
            return 0;
        }
        if (primeiroNumero >= 1 && primeiroNumero <= 126) {
            return 8;
        } else if (primeiroNumero >= 128 && primeiroNumero <= 191) {
            return 16;
        } else if (primeiroNumero >= 192 && primeiroNumero <= 223) {
            return 24;
        }

        return 0;
    }

    public static boolean validarIP(String ip) {
        String[] octetos = ip.split("\\.");
        if (octetos.length != 4) {
            return false;
        }
        for (String o : octetos) {
            if (converterParaInt(o) == -1) {
                return false;
            }
        }
        return true;
    }

    public static String calcularEnderecoRede(String[] octetos, int cidr) {
        switch (cidr) {
            case 8:
                return octetos[0] + ".0.0.0";
            case 16:
                return octetos[0] + "." + octetos[1] + ".0.0";
            case 24:
                return octetos[0] + "." + octetos[1] + "." + octetos[2] + ".0";
            default:
                return "não suportado";
        }
    }

    public static String calcularEnderecoBroadcast(String[] octetos, int cidr) {
        switch (cidr) {
            case 8:
                return octetos[0] + ".255.255.255";
            case 16:
                return octetos[0] + "." + octetos[1] + ".255.255";
            case 24:
                return octetos[0] + "." + octetos[1] + "." + octetos[2] + ".255";
            default:
                return "suportado";
        }
    }

    public static String obterPrimeiroHost(String enderecoRede) {
        int lastDot = enderecoRede.lastIndexOf('.');
        return enderecoRede.substring(0, lastDot + 1) + "1";
    }

    public static String obterUltimoHost(String enderecoBroadcast) {
        int lastDot = enderecoBroadcast.lastIndexOf('.');
        return enderecoBroadcast.substring(0, lastDot + 1) + "254";
    }

    public static String determinarClasse(String ip) {
        int cidrPadrao = obterMascaraPadrao(ip);
        switch (cidrPadrao) {
            case 8:
                return "A";
            case 16:
                return "B";
            case 24:
                return "C";
            default:
                return "D/E ou indefinida"; 
        }
    }

    public static boolean validarEProcessarEntrada(String entrada) {
        String ip;
        int cidr;

        if (entrada.contains("/")) {
            String[] partes = entrada.split("/");
            if (partes.length != 2) {
                return false;
            }
            ip = partes[0].trim();
            try {
                cidr = Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                return false;
            }
            if (cidr < 1 || cidr > 32) {
                return false;
            }
        } else {
            ip = entrada;
            cidr = obterMascaraPadrao(ip);
            if (cidr == 0) {
                return false;
            }
            entrada = ip + "/" + cidr;
        }

        if (!validarIP(ip)) {
            return false;
        }

        exibirInformacoes(ip, cidr);
        return true;
    }

    public static void exibirInformacoes(String ip, int cidr) {
        String[] octetos = ip.split("\\.");
        String classe = determinarClasse(ip);
        String networkAddr = calcularEnderecoRede(octetos, cidr);
        String broadcastAddr = calcularEnderecoBroadcast(octetos, cidr);

        int hostsUtilizaveis;
        if (cidr < 31) {
            hostsUtilizaveis = (int) Math.pow(2, 32 - cidr) - 2;
        } else if (cidr == 31) {
            hostsUtilizaveis = 2;
        } else {
            hostsUtilizaveis = 1;
        }

        String primeiroHost;
        if (hostsUtilizaveis > 0) {
            primeiroHost = obterPrimeiroHost(networkAddr);
        } else {
            primeiroHost = "N/A";
        }

        String ultimoHost;
        if (hostsUtilizaveis > 0) {
            ultimoHost = obterUltimoHost(broadcastAddr);
        } else {
            ultimoHost = "N/A";
        }

        System.out.println("Classe: " + classe);
        System.out.println("Endereço de Rede: " + networkAddr);
        System.out.println("Endereço de Broadcast: " + broadcastAddr);
        System.out.println("Faixa de Hosts:");
        System.out.println("Início: " + primeiroHost);
        System.out.println("Fim: " + ultimoHost);
    
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Digite um IP: ");
        String entrada = scanner.nextLine().trim();

        if (!validarEProcessarEntrada(entrada)) {
            System.out.println("Entrada inválida.");
        }

        scanner.close();
    }
}
