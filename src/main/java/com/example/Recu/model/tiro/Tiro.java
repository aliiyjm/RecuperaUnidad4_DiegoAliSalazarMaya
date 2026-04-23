
@Entity
@Table(name = "tiro")
@Getter
@Setter
@NoArgsConstructor
public class Tiro {
    @Id
    @GeneratedValue(strategy= GenerationType.INDENTITY)
    private Long Id;

    @ManyToOne
    @JoinColumn(name = "id_partida")
    private Partida partida;

    private int valorDado1;
    private int valorDado2;
    private int suma;
    private boolean esGanador;
}
