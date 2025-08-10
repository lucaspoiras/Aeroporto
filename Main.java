public static void main(String[] args) {
        Aeroporto aeroporto = new Aeroporto();
        for (int i = 0; i < 30; i++) {  
            aeroporto.proximoTick();
            try {
                Thread.sleep(1000); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }